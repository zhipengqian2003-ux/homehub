package com.qianzhipeng.video.dto;

import org.springframework.web.socket.WebSocketSession;

import java.util.List;

/**
 * 加入房间的结果。
 *
 * @param roomId           房间号
 * @param selfId           当前成员的会话 ID
 * @param name             当前成员的显示名
 * @param existingPeers    加入前房间内已有成员（发给客户端）
 * @param broadcastTargets 需要通知 {@code peer-joined} 的会话（仅服务端使用）
 */
public record JoinResult(String roomId,
                         String selfId,
                         String name,
                         List<PeerInfo> existingPeers,
                         List<WebSocketSession> broadcastTargets) {
}
