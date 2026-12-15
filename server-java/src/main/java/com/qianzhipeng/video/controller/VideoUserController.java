package com.qianzhipeng.video.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.meal.dto.AuthResponse;
import com.qianzhipeng.meal.dto.UserCredentialsRequest;
import com.qianzhipeng.video.service.VideoUserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/video/user")
public class VideoUserController {
    private final VideoUserService service;

    public VideoUserController(VideoUserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody UserCredentialsRequest request) {
        try { return service.register(request.username(), request.password()); }
        catch (Exception e) { throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody UserCredentialsRequest request) {
        try { return service.login(request.username(), request.password()); }
        catch (Exception e) { throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
