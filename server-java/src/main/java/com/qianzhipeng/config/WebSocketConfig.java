package com.qianzhipeng.config;

import com.qianzhipeng.video.handler.VideoHandshakeInterceptor;
import com.qianzhipeng.video.handler.VideoSignalingHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

/**
 * 视频通话信令 WebSocket 配置。
 * <p>
 * 端点：{@code /api/ws}，握手阶段通过 {@code ?token=<JWT>} 鉴权。
 * 与 REST 接口一样允许跨域（开发时前端在 5174 端口，生产由 Nginx 同源代理）。
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final VideoSignalingHandler videoSignalingHandler;
    private final VideoHandshakeInterceptor videoHandshakeInterceptor;

    public WebSocketConfig(VideoSignalingHandler videoSignalingHandler,
                           VideoHandshakeInterceptor videoHandshakeInterceptor) {
        this.videoSignalingHandler = videoSignalingHandler;
        this.videoHandshakeInterceptor = videoHandshakeInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(videoSignalingHandler, "/api/ws")
                .addInterceptors(videoHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }

    /**
     * SDP 报文通常几 KB，默认 8KB 缓冲区偶尔会不够，这里放宽到 64KB。
     * 会话空闲超时设为 1 小时，前端另有 25 秒一次的 ping 保活。
     */
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(64 * 1024);
        container.setMaxBinaryMessageBufferSize(64 * 1024);
        container.setMaxSessionIdleTimeout(3_600_000L);
        return container;
    }
}
