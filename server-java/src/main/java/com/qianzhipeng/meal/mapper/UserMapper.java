package com.qianzhipeng.meal.mapper;

import com.qianzhipeng.meal.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * meal 用户表 {@code meal_users} 的持久层。
 * 这里只有两条简单 SQL，直接使用 MyBatis 注解；复杂 SQL 可放到 resources/mapper/*.xml。
 */
@Mapper
public interface UserMapper {

    /**
     * 按用户名查询用户（含密码哈希），用于注册查重和登录校验。
     *
     * @param username 用户名（已 trim）
     * @return 匹配的用户；不存在时返回 {@code null}
     */
    @Select("SELECT id, username, password, created_at FROM meal_users WHERE username = #{username} LIMIT 1")
    User findByUsername(@Param("username") String username);

    /**
     * 新增用户。
     * {@code useGeneratedKeys = true} 会把数据库自增主键回填到 {@code user.id}，
     * 方便注册成功后立即签发 JWT。
     *
     * @param user 用户名与 bcrypt 密码哈希
     * @return 受影响行数
     */
    @Insert("INSERT INTO meal_users (username, password) VALUES (#{username}, #{password})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
