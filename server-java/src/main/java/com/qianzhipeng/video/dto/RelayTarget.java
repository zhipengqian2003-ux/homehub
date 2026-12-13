package com.qianzhipeng.video.dto;

import org.springframework.web.socket.WebSocketSession;

/**
 * 信令转发目标。
 *
 * @param self          发送者的公开信息
 * @param targetSession 接收者的 WebSocket 会话
 */
public record RelayTarget(PeerInfo self, WebSocketSession targetSession) {
}
