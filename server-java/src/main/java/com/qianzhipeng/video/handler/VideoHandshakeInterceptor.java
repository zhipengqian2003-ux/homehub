package com.qianzhipeng.video.handler;

import com.qianzhipeng.common.auth.AuthAttributes;
import com.qianzhipeng.common.auth.JwtUtil;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * 视频通话 WebSocket 握手鉴权。
 * <p>
 * 浏览器的 WebSocket API 不能自定义 Authorization 头，因此沿用 Node 生态常见做法：
 * 连接地址为 {@code /api/ws?token=<JWT>}。校验通过后把 userId 放入会话属性，
 * 校验失败直接拒绝握手。
 */
@Component
public class VideoHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    public VideoHandshakeInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 校验 URL 上的 token，并把 userId 写入 WebSocket 会话属性。
     *
     * @return true 允许建立连接；false 拒绝握手
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return false;
        }

        String token = servletRequest.getServletRequest().getParameter("token");
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Integer userId = jwtUtil.getUserId(token);
            if (userId == null || !"video".equals(jwtUtil.getSystem(token))) {
                return false;
            }
            attributes.put(AuthAttributes.USER_ID, userId);
            return true;
        } catch (Exception e) {
            // 签名错误、过期、格式错误统一拒绝
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {
        // 无需处理
    }
}
