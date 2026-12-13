package com.qianzhipeng.video.dto;

/**
 * 房间内成员的公开信息，会直接发给客户端。
 *
 * @param id   成员在本房间中的唯一标识（WebSocket sessionId）
 * @param name 成员显示名
 */
public record PeerInfo(String id, String name) {
}
