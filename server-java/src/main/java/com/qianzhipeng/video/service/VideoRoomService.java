package com.qianzhipeng.video.service;

import com.qianzhipeng.common.auth.AuthAttributes;
import com.qianzhipeng.video.dto.JoinResult;
import com.qianzhipeng.video.dto.LeaveResult;
import com.qianzhipeng.video.dto.PeerInfo;
import com.qianzhipeng.video.dto.RelayTarget;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 视频通话房间服务：维护房间成员与 WebSocket 会话的映射。
 * <p>
 * 只负责业务状态（谁在哪个房间、消息应该转发给谁），不负责 JSON 序列化与网络发送；
 * 这些由 {@code VideoSignalingHandler} 完成。
 * <p>
 * 房间数据保存在内存中，服务重启后清空；适合家庭/小团队场景。
 */
@Service
public class VideoRoomService {

    /** 房间号：1-64 位字母、数字、下划线或短横线 */
    private static final Pattern ROOM_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,64}");

    private static final int MAX_NAME_LENGTH = 32;

    private static final String ATTR_ROOM = "videoRoomId";
    private static final String ATTR_JOINED = "videoJoined";

    /** roomId -> 房间；房间空了立即移除 */
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    /**
     * 校验房间号格式。加入房间前调用，避免非法房间号导致先退出原房间。
     *
     * @throws IllegalArgumentException 房间号为空或格式不合法
     */
    public void validateRoom(String roomId) {
        String normalized = roomId == null ? "" : roomId.trim();
        if (!ROOM_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("房间号只能包含字母、数字、下划线和短横线（1-64 位）");
        }
    }

    /**
     * 加入房间：把会话加入房间，返回已有成员。
     *
     * @return 加入结果，包含已有成员和需要通知的会话
     */
    public JoinResult join(WebSocketSession session, String roomId, String name) {
        validateRoom(roomId);
        String normalizedRoomId = roomId.trim();
        String displayName = normalizeName(session, name);

        Room room = rooms.computeIfAbsent(normalizedRoomId, key -> new Room());

        List<PeerInfo> existingPeers = new ArrayList<>();
        for (Peer peer : room.peers.values()) {
            existingPeers.add(new PeerInfo(peer.id(), peer.name()));
        }

        Peer peer = new Peer(session.getId(), displayName, session);
        room.peers.put(peer.id(), peer);

        session.getAttributes().put(ATTR_ROOM, normalizedRoomId);
        session.getAttributes().put(ATTR_JOINED, Boolean.TRUE);

        List<WebSocketSession> broadcastTargets = new ArrayList<>();
        for (Peer other : room.peers.values()) {
            if (!other.id().equals(peer.id())) {
                broadcastTargets.add(other.session());
            }
        }

        return new JoinResult(normalizedRoomId, peer.id(), displayName, existingPeers, broadcastTargets);
    }

    /**
     * 离开房间（幂等）。
     *
     * @return 离开结果；如果本来就不在房间中，{@code peer} 为 {@code null}
     */
    public LeaveResult leave(WebSocketSession session) {
        String roomId = (String) session.getAttributes().remove(ATTR_ROOM);
        session.getAttributes().remove(ATTR_JOINED);

        if (roomId == null) {
            return new LeaveResult(null, null, List.of());
        }

        Room room = rooms.get(roomId);
        if (room == null) {
            return new LeaveResult(roomId, null, List.of());
        }

        Peer peer = room.peers.remove(session.getId());
        List<WebSocketSession> remainingSessions = new ArrayList<>();
        for (Peer other : room.peers.values()) {
            remainingSessions.add(other.session());
        }
        if (room.peers.isEmpty()) {
            rooms.remove(roomId, room);
        }

        PeerInfo peerInfo = peer == null ? null : new PeerInfo(peer.id(), peer.name());
        return new LeaveResult(roomId, peerInfo, remainingSessions);
    }

    /**
     * 解析 offer / answer / ice 的转发目标。
     *
     * @return 发送者信息与目标会话
     * @throws IllegalArgumentException 未加入房间、房间不存在或目标不在房间中
     */
    public RelayTarget resolveTarget(WebSocketSession session, String targetId) {
        String roomId = (String) session.getAttributes().get(ATTR_ROOM);
        if (roomId == null || !Boolean.TRUE.equals(session.getAttributes().get(ATTR_JOINED))) {
            throw new IllegalArgumentException("请先加入房间");
        }

        Room room = rooms.get(roomId);
        if (room == null) {
            throw new IllegalArgumentException("房间不存在");
        }

        Peer target = room.peers.get(targetId);
        if (target == null) {
            throw new IllegalArgumentException("目标用户不在房间中");
        }

        Peer self = room.peers.get(session.getId());
        if (self == null) {
            throw new IllegalArgumentException("请先加入房间");
        }

        return new RelayTarget(new PeerInfo(self.id(), self.name()), target.session());
    }

    private String normalizeName(WebSocketSession session, String name) {
        String normalized = name == null ? "" : name.trim();
        if (normalized.isEmpty()) {
            normalized = "访客" + session.getAttributes().get(AuthAttributes.USER_ID);
        }
        if (normalized.length() > MAX_NAME_LENGTH) {
            normalized = normalized.substring(0, MAX_NAME_LENGTH);
        }
        return normalized;
    }

    /** 房间成员 */
    private record Peer(String id, String name, WebSocketSession session) {
    }

    /** 内存房间，成员使用 sessionId 作为唯一标识（同一账号可在多个设备加入） */
    private static final class Room {
        private final Map<String, Peer> peers = new ConcurrentHashMap<>();
    }
}
