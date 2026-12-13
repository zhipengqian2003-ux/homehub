package com.qianzhipeng.meal.dto;

/**
 * 登录 / 注册响应中的用户信息。
 */
public record UserInfo(
        /** 用户 ID */
        Integer id,
        /** 用户名 */
        String username) {
}
