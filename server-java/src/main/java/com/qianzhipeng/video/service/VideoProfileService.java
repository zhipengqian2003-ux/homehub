package com.qianzhipeng.video.service;

import com.qianzhipeng.video.dto.VideoProfile;
import com.qianzhipeng.video.dto.VideoProfileRequest;
import com.qianzhipeng.video.mapper.VideoProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class VideoProfileService {
    private final VideoProfileMapper mapper;

    public VideoProfileService(VideoProfileMapper mapper) {
        this.mapper = mapper;
    }

    @Transactional
    public VideoProfile get(Integer userId) {
        String generatedRoom = "room-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        mapper.createDefaultIfMissing(userId, generatedRoom);
        VideoProfile profile = mapper.findByUserId(userId);
        if (profile == null) throw new IllegalArgumentException("找不到当前用户");
        return profile;
    }

    @Transactional
    public VideoProfile save(Integer userId, VideoProfileRequest request) {
        if (request == null) throw new IllegalArgumentException("资料不能为空");
        String nickname = request.nickname() == null ? "" : request.nickname().trim();
        String roomId = request.roomId() == null ? "" : request.roomId().trim();
        if (nickname.isEmpty() || nickname.length() > 32) throw new IllegalArgumentException("昵称需为1到32个字符");
        if (!roomId.matches("[A-Za-z0-9_-]{1,64}")) throw new IllegalArgumentException("房间号只能用字母、数字、_ 或 -，长度为1到64位");
        get(userId);
        mapper.update(userId, nickname, roomId);
        return mapper.findByUserId(userId);
    }
}
