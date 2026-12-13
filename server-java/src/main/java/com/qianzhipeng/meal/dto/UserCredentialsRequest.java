package com.qianzhipeng.meal.dto;

/**
 * 登录 / 注册请求体，对应前端提交的 {@code { username, password }}。
 * 密码为明文，仅在 HTTPS 传输与登录校验时使用，落库前会做 bcrypt 哈希。
 */
public record UserCredentialsRequest(
        /** 用户名 */
        String username,
        /** 明文密码 */
        String password) {
}
