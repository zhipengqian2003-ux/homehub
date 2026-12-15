package com.qianzhipeng.video.service;

import com.qianzhipeng.common.auth.JwtUtil;
import com.qianzhipeng.meal.dto.AuthResponse;
import com.qianzhipeng.meal.dto.UserInfo;
import com.qianzhipeng.meal.entity.User;
import com.qianzhipeng.video.mapper.VideoUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class VideoUserService {
    private final VideoUserMapper mapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public VideoUserService(VideoUserMapper mapper, JwtUtil jwtUtil) {
        this.mapper = mapper;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(String username, String password) {
        if (username == null || username.trim().length() < 2) throw new IllegalArgumentException("用户名至少2个字符");
        if (password == null || password.length() < 6) throw new IllegalArgumentException("密码至少6位");
        String normalized = username.trim();
        if (mapper.findByUsername(normalized) != null) throw new IllegalArgumentException("视频账号用户名已存在");
        User user = new User();
        user.setUsername(normalized);
        user.setPassword(passwordEncoder.encode(password));
        mapper.insert(user);
        return response(user);
    }

    public AuthResponse login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new IllegalArgumentException("请输入用户名和密码");
        User user = mapper.findByUsername(username.trim());
        if (user == null || !passwordEncoder.matches(password, user.getPassword()))
            throw new IllegalArgumentException("视频用户名或密码错误");
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(new UserInfo(user.getId(), user.getUsername()), jwtUtil.generateToken(user.getId(), "video"));
    }
}
