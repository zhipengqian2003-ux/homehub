package com.qianzhipeng.meal.service;

import com.qianzhipeng.common.auth.JwtUtil;
import com.qianzhipeng.meal.dto.AuthResponse;
import com.qianzhipeng.meal.dto.UserInfo;
import com.qianzhipeng.meal.entity.User;
import com.qianzhipeng.meal.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户业务：注册、登录、密码哈希与 JWT 签发。
 * <p>
 * 密码使用 {@link BCryptPasswordEncoder}，兼容原 Node 版 bcryptjs 生成的
 * {@code $2a$} / {@code $2b$} 哈希，因此历史用户无需重置密码。
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    /** 无状态、线程安全的密码编码器，可直接作为单例复用 */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 注册新用户：校验用户名/密码长度与用户名唯一性，密码哈希后入库。
     *
     * @param username 用户名，去除首尾空格后至少 2 个字符
     * @param password 明文密码，至少 6 位
     * @return 新用户信息与 JWT
     * @throws IllegalArgumentException 校验失败时抛出，由 Controller 转为 400
     */
    public AuthResponse register(String username, String password) {
        if (username == null || username.trim().length() < 2) {
            throw new IllegalArgumentException("用户名至少2个字符");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码至少6位");
        }

        String name = username.trim();
        // 数据库 username 有唯一索引，这里先查询以返回友好的错误提示
        if (userMapper.findByUsername(name) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(name);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.insert(user);

        return buildAuthResponse(user);
    }

    /**
     * 登录：按用户名查询用户，再用 bcrypt 校验密码。
     * 用户不存在与密码错误统一返回同一提示，避免暴露账号是否存在。
     *
     * @param username 用户名
     * @param password 明文密码
     * @return 用户信息与 JWT
     * @throws IllegalArgumentException 用户名或密码为空、账号或密码错误时抛出
     */
    public AuthResponse login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("请输入用户名和密码");
        }

        User user = userMapper.findByUsername(username.trim());
        // 兼容 Node/BCrypt($2a$/$2b$) 生成的历史密码哈希
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        return buildAuthResponse(user);
    }

    /**
     * 构造登录/注册响应：用户基本信息 + 新签发的 JWT。
     */
    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
                new UserInfo(user.getId(), user.getUsername()),
                jwtUtil.generateToken(user.getId()));
    }
}
