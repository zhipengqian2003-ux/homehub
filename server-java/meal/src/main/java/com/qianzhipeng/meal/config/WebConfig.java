package com.qianzhipeng.meal.config;

import com.qianzhipeng.meal.auth.AuthInterceptor;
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
     * 仅 /api/user/** 无需登录，其余接口都需要 Authorization: Bearer &lt;token&gt;。
     * 这里只拦截业务接口，静态资源和用户接口不受影响。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(
                        "/api/restaurants", "/api/restaurants/**",
                        "/api/dishes", "/api/dishes/**",
                        "/api/weights", "/api/weights/**",
                        "/api/lottery", "/api/lottery/**");
    }
}
