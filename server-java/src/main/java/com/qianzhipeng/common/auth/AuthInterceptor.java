package com.qianzhipeng.common.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 登录校验拦截器，行为与 Express 的 middleware/auth.js 对齐：
 * <ul>
 *     <li>未携带 token：401 {@code {"error": "请先登录"}}</li>
 *     <li>token 无效/过期：401 {@code {"error": "登录已过期，请重新登录"}}</li>
 * </ul>
 * 校验通过后把 userId 写入 request attribute，Controller 通过
 * {@link org.springframework.web.bind.annotation.RequestAttribute} 直接获取。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** request attribute 的 key，Controller 用 @RequestAttribute(USER_ID_ATTRIBUTE) 读取 */
    public static final String USER_ID_ATTRIBUTE = AuthAttributes.USER_ID;

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 请求进入 Controller 之前执行登录校验。
     *
     * @return true 表示放行；false 表示已直接写出 401 响应，不再继续
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 放行 CORS 预检请求，否则浏览器跨域调用会在预检阶段就被拦截
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 与 Node 的 req.headers.authorization?.replace('Bearer ', '') 保持一致
        String authorization = request.getHeader("Authorization");
        String token = authorization == null ? null : authorization.replace("Bearer ", "");
        if (token == null || token.isEmpty()) {
            writeUnauthorized(response, "请先登录");
            return false;
        }

        try {
            Integer userId = jwtUtil.getUserId(token);
            // getRequestURI() includes Spring's configured context path (normally /homehub).
            // Strip it before deciding which isolated account namespace the endpoint belongs to.
            String requestPath = request.getRequestURI().substring(request.getContextPath().length());
            String expectedSystem = requestPath.startsWith("/api/video/") ? "video" : "meal";
            String actualSystem = jwtUtil.getSystem(token);
            // Legacy tokens without a system claim are meal tokens; never accept them for video.
            if (userId == null || (actualSystem == null ? !expectedSystem.equals("meal") : !expectedSystem.equals(actualSystem))) {
                writeUnauthorized(response, "登录已过期，请重新登录");
                return false;
            }
            // 把用户 ID 传给后续 Controller，避免每个接口都重新解析 token
            request.setAttribute(USER_ID_ATTRIBUTE, userId);
            return true;
        } catch (Exception e) {
            // token 签名错误、格式错误、已过期等统一按“登录过期”处理
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }
    }

    /**
     * 直接写出 401 JSON 响应，格式与原 Express 版一致。
     */
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
