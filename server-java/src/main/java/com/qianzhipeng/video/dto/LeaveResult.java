package com.qianzhipeng.video.dto;

import org.springframework.web.socket.WebSocketSession;

import java.util.List;

/**
 * 离开房间的结果。
 *
 * @param roomId            离开的房间号；不在房间时为 {@code null}
 * @param peer              离开的成员；不在房间时为 {@code null}
 * @param remainingSessions 房间内剩余成员的会话（用于广播 {@code peer-left}，仅服务端使用）
 */
public record LeaveResult(String roomId,
                          PeerInfo peer,
                          List<WebSocketSession> remainingSessions) {
}
