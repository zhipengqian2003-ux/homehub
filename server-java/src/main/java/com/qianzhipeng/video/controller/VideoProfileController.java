package com.qianzhipeng.video.controller;

import com.qianzhipeng.common.auth.AuthInterceptor;
import com.qianzhipeng.video.dto.VideoProfile;
import com.qianzhipeng.video.dto.VideoProfileRequest;
import com.qianzhipeng.video.service.VideoProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/video/user/profile")
public class VideoProfileController {
    private final VideoProfileService service;

    public VideoProfileController(VideoProfileService service) {
        this.service = service;
    }

    @GetMapping
    public VideoProfile get(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId) {
        return service.get(userId);
    }

    @PutMapping
    public VideoProfile save(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                             @RequestBody VideoProfileRequest request) {
        return service.save(userId, request);
    }
}
