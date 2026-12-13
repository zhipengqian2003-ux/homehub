package com.qianzhipeng.common.auth;

/**
 * 认证相关的共享常量。
 * <p>
 * REST 请求（{@code request.setAttribute}）与 WebSocket 会话
 * （{@code session.getAttributes()}）使用同一个 key，方便视频信令直接读取登录用户 ID。
 */
public final class AuthAttributes {

    /** 登录用户 ID 在 request / WebSocket session attributes 中的 key。 */
    public static final String USER_ID = "userId";

    private AuthAttributes() {
    }
}
