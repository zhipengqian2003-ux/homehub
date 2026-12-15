package com.qianzhipeng.config;

import com.qianzhipeng.common.auth.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：跨域规则与登录拦截器注册。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /**
     * 与 Express 的 app.use(cors()) 保持一致：允许任意来源跨域。
     * allowedOriginPatterns 支持携带凭据的场景，allowedHeaders("*") 允许前端带 Authorization。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    /**
     * 按模块划分接口前缀：meal 为 {@code /api/meal/**}，video 为 {@code /api/video/**}。
     * 仅两个模块下的 user 接口（登录/注册）无需登录，其余接口都需要
     * Authorization: Bearer &lt;token&gt;。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/meal/**", "/api/video/**")
                .excludePathPatterns(
                        "/api/meal/user/login", "/api/meal/user/register",
                        "/api/video/user/login", "/api/video/user/register");
    }
}
