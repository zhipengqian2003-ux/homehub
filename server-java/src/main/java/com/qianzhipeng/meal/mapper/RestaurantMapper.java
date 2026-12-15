package com.qianzhipeng.meal.mapper;

import com.qianzhipeng.meal.entity.Restaurant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 饭店表 {@code restaurants} 的持久层。
 * <p>
 * {@link #findAllByUserId} 带有 LEFT JOIN + GROUP BY，SQL 放在
 * {@code resources/mapper/RestaurantMapper.xml}；其余简单 SQL 使用注解。
 */
@Mapper
public interface RestaurantMapper {

    /**
     * 后台列表：查询当前用户的全部饭店，并统计每家饭店的菜品数量。
     * SQL 见 {@code resources/mapper/RestaurantMapper.xml}。
     *
     * @param userId 当前登录用户 ID
     * @return 按创建时间倒序排列的饭店列表
     */
    List<Restaurant> findAllByUserId(@Param("userId") Integer userId);

    /**
     * 抽奖用：查询当前用户已启用的饭店。
     *
     * @param userId 当前登录用户 ID
     * @return 启用中的饭店列表；没有时返回空集合
     */
    @Select("""
            SELECT id, user_id, name, enabled, created_at
            FROM meal_restaurants
            WHERE user_id = #{userId} AND enabled = 1
            ORDER BY created_at DESC
            """)
    List<Restaurant> findEnabledByUserId(@Param("userId") Integer userId);

    /**
     * 新增饭店，默认由 Service 设置 enabled = 1。
     * 自增主键会回填到 {@code restaurant.id}。
     *
     * @return 受影响行数
     */
    @Insert("INSERT INTO meal_restaurants (user_id, name) VALUES (#{userId}, #{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Restaurant restaurant);

    /**
     * 启用 / 停用饭店。
     *
     * @param id      饭店 ID
     * @param enabled 1 启用，0 停用
     * @return 受影响行数
     */
    @Update("UPDATE meal_restaurants SET enabled = #{enabled} WHERE id = #{id}")
    int updateEnabled(@Param("id") Integer id, @Param("enabled") Integer enabled);

    /**
     * 删除饭店。
     * 数据库外键为 ON DELETE CASCADE，该饭店下的菜品会一并删除。
     *
     * @param id 饭店 ID
     * @return 受影响行数
     */
    @Delete("DELETE FROM meal_restaurants WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}
