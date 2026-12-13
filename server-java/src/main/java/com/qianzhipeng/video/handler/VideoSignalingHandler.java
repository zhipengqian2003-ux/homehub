package com.qianzhipeng.video.handler;

import com.qianzhipeng.video.dto.JoinResult;
import com.qianzhipeng.video.dto.LeaveResult;
import com.qianzhipeng.video.dto.RelayTarget;
import com.qianzhipeng.video.service.VideoRoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 视频通话信令处理器（WebRTC 房间制）。
 * <p>
 * 负责 WebSocket 消息的解析与发送，房间成员状态交给 {@link VideoRoomService}：
 * <ul>
 *     <li>客户端连接 {@code /api/ws?token=<JWT>}（握手阶段由
 *         {@link VideoHandshakeInterceptor} 校验）</li>
 *     <li>发送 {@code join} 加入房间，服务端返回房间内已有成员</li>
 *     <li>成员之间通过 {@code offer} / {@code answer} / {@code ice} 消息建立 P2P 连接</li>
 *     <li>{@code leave} 或断开连接时广播 {@code peer-left}</li>
 * </ul>
 * 服务端只负责转发信令，不处理音视频媒体流。
 */
@Component
public class VideoSignalingHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(VideoSignalingHandler.class);

    private final ObjectMapper objectMapper;
    private final VideoRoomService roomService;

    public VideoSignalingHandler(ObjectMapper objectMapper, VideoRoomService roomService) {
        this.objectMapper = objectMapper;
        this.roomService = roomService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.debug("Video WebSocket connected: {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        JsonNode node;
        try {
            node = objectMapper.readTree(message.getPayload());
        } catch (Exception e) {
            sendError(session, "消息格式错误");
            return;
        }

        String type = node.path("type").asText("");
        switch (type) {
            case "join" -> join(session, node);
            case "offer", "answer", "ice" -> relay(session, node, type);
            case "leave" -> leave(session, true);
            case "ping" -> send(session, Map.of("type", "pong"));
            default -> sendError(session, "未知消息类型: " + type);
        }
    }

    /**
     * 加入房间：先退出原房间（如有），再加入新房间。
     * 新人由自己向已有成员发起 offer（mesh 拓扑）。
     */
    private void join(WebSocketSession session, JsonNode node) {
        String roomId = node.path("room").asText("");
        String name = node.path("name").asText("");

        // 先校验房间号，避免非法房间号导致用户先被移出原房间
        try {
            roomService.validateRoom(roomId);
        } catch (IllegalArgumentException e) {
            sendError(session, e.getMessage());
            return;
        }

        // 重复 join 时先退出原房间，并通知原房间成员
        LeaveResult old = roomService.leave(session);
        if (old.peer() != null) {
            broadcast(old.remainingSessions(),
                    Map.of("type", "peer-left", "peerId", old.peer().id()));
        }

        JoinResult joined;
        try {
            joined = roomService.join(session, roomId, name);
        } catch (IllegalArgumentException e) {
            sendError(session, e.getMessage());
            return;
        }

        send(session, Map.of(
                "type", "joined",
                "room", joined.roomId(),
                "selfId", joined.selfId(),
                "peers", joined.existingPeers()));

        broadcast(joined.broadcastTargets(), Map.of(
                "type", "peer-joined",
                "peer", Map.of("id", joined.selfId(), "name", joined.name())));

        log.info("Peer {} ({}) joined room {}, size={}",
                joined.selfId(), joined.name(), joined.roomId(), joined.existingPeers().size() + 1);
    }

    /**
     * 转发 offer / answer / ice 到房间内的目标成员。
     * 服务端只补上 from / fromName，SDP 与 candidate 原样透传。
     */
    private void relay(WebSocketSession session, JsonNode node, String type) {
        RelayTarget target;
        try {
            target = roomService.resolveTarget(session, node.path("target").asText(""));
        } catch (IllegalArgumentException e) {
            sendError(session, e.getMessage());
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", type);
        payload.put("from", target.self().id());
        payload.put("fromName", target.self().name());
        payload.put("sdp", node.get("sdp"));
        payload.put("candidate", node.get("candidate"));
        send(target.targetSession(), payload);
    }

    /**
     * 离开房间：广播 peer-left 并清理空房间。
     *
     * @param notifySelf 是否为主动 leave（主动离开时给客户端回一条 left）
     */
    private void leave(WebSocketSession session, boolean notifySelf) {
        LeaveResult result = roomService.leave(session);

        if (result.peer() != null) {
            broadcast(result.remainingSessions(),
                    Map.of("type", "peer-left", "peerId", result.peer().id()));
            log.info("Peer {} left room {}, size={}",
                    result.peer().id(), result.roomId(), result.remainingSessions().size());
        }

        if (notifySelf) {
            send(session, Map.of("type", "left"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        leave(session, false);
        log.debug("Video WebSocket closed: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("Video WebSocket transport error: {}", session.getId(), exception);
        leave(session, false);
        try {
            session.close(CloseStatus.SERVER_ERROR);
        } catch (IOException ignored) {
            // 连接已断开时忽略
        }
    }

    private void broadcast(List<WebSocketSession> sessions, Object payload) {
        for (WebSocketSession session : sessions) {
            send(session, payload);
        }
    }

    private void sendError(WebSocketSession session, String message) {
        send(session, Map.of("type", "error", "message", message));
    }

    /**
     * 序列化后发送。Tomcat 的 WebSocketSession 不允许并发发送，这里对 session 加锁。
     */
    private void send(WebSocketSession session, Object payload) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (Exception e) {
            log.warn("Failed to send WebSocket message to {}", session.getId(), e);
        }
    }
}
