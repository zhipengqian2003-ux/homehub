package com.qianzhipeng.meal.dto;

/**
 * 登录 / 注册响应：{@code { user: { id, username }, token }}。
 */
public record AuthResponse(
        /** 用户基本信息 */
        UserInfo user,
        /** JWT，前端后续请求放在 Authorization: Bearer &lt;token&gt; 中 */
        String token) {
}
