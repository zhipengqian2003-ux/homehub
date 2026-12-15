package com.qianzhipeng.common.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * JWT 工具类。密钥、载荷（userId）与 Node 版 jsonwebtoken 保持一致，
 * 因此旧前端 localStorage 中已签发的 token 仍然有效。
 * <p>
 * 使用 HMAC256 对称签名，payload 为 {@code { userId, iat, exp }}。
 */
@Component
public class JwtUtil {

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long expiresInSeconds;

    /**
     * @param secret           签名密钥，由 application.yml 的 app.jwt.secret 注入
     * @param expiresInSeconds token 有效期（秒），默认十年
     */
    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expires-in-seconds:315360000}") long expiresInSeconds) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).build();
        this.expiresInSeconds = expiresInSeconds;
    }

    /**
     * 为指定用户签发 token。
     *
     * @param userId 用户 ID，写入自定义 claim {@code userId}
     * @return 签名后的 JWT
     */
    public String generateToken(Integer userId) {
        return generateToken(userId, "meal");
    }

    public String generateToken(Integer userId, String system) {
        Instant now = Instant.now();
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("system", system)
                .withIssuedAt(now)
                .withExpiresAt(now.plusSeconds(expiresInSeconds))
                .sign(algorithm);
    }

    /**
     * 校验 token 并取出 userId；校验失败会抛出 JWTVerificationException。
     *
     * @param token 前端 Authorization 头中的 Bearer token
     * @return token 中的 userId
     * @throws com.auth0.jwt.exceptions.JWTVerificationException 签名错误、格式错误或已过期
     */
    public Integer getUserId(String token) {
        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim("userId").asInt();
    }

    public String getSystem(String token) {
        return verifier.verify(token).getClaim("system").asString();
    }
}
