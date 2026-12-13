package com.qianzhipeng.meal.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.meal.dto.AuthResponse;
import com.qianzhipeng.meal.dto.UserCredentialsRequest;
import com.qianzhipeng.meal.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口（无需登录）。
 * <ul>
 *     <li>POST /api/meal/user/register、/api/video/user/register</li>
 *     <li>POST /api/meal/user/login、/api/video/user/login</li>
 * </ul>
 * 同时注册在两个模块前缀下，方便 meal / video 两个前端各自调用。
 * 成功时直接返回 {@code { user, token }}；业务校验失败统一返回 400，
 * 与原 Express 版的 res.status(400) 行为一致。
 */
@RestController
@RequestMapping({"/api/meal/user", "/api/video/user"})
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 注册新用户。
     *
     * @param request 用户名与明文密码
     * @return 用户信息与新签发的 JWT
     * @throws ApiException 参数不合法或用户名已存在时抛出 400
     */
    @PostMapping("/register")
    public AuthResponse register(@RequestBody UserCredentialsRequest request) {
        try {
            return userService.register(request.username(), request.password());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 登录并签发 JWT。
     *
     * @param request 用户名与明文密码
     * @return 用户信息与 JWT
     * @throws ApiException 用户名/密码为空或校验失败时抛出 400
     */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody UserCredentialsRequest request) {
        try {
            return userService.login(request.username(), request.password());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
