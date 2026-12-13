package com.qianzhipeng.meal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应 {@code users} 表。
 * 密码只用于登录校验，序列化时通过 {@link JsonIgnore} 排除，避免泄露到响应中。
 */
@Data
public class User {

    /** 主键，数据库自增 */
    private Integer id;

    /** 用户名，数据库唯一 */
    private String username;

    /** bcrypt 哈希，禁止序列化到响应中 */
    @JsonIgnore
    private String password;

    /** 注册时间，由数据库默认值生成 */
    private LocalDateTime createdAt;
}
