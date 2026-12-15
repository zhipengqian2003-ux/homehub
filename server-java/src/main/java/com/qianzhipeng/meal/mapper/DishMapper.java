package com.qianzhipeng.meal.mapper;

import com.qianzhipeng.meal.entity.Dish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 菜品表 {@code dishes} 的持久层。
 * <p>
 * 需要关联饭店、带动态条件的 {@link #findEnabled} 放在
 * {@code resources/mapper/DishMapper.xml}；单表 CRUD 使用注解。
 */
@Mapper
public interface DishMapper {

    /**
     * 后台：查询某饭店下的全部菜品（不区分启用状态）。
     *
     * @param restaurantId 饭店 ID
     * @return 按创建时间倒序排列的菜品列表
     */
    @Select("""
            SELECT id, restaurant_id, name, price, enabled, created_at
            FROM meal_dishes
            WHERE restaurant_id = #{restaurantId}
            ORDER BY created_at DESC
            """)
    List<Dish> findByRestaurantId(@Param("restaurantId") Integer restaurantId);

    /**
     * 当前用户可用的菜品（菜品与所属饭店都必须启用）。
     * restaurantId 为空时查全部，不为空时只查指定饭店；动态 SQL 见
     * {@code resources/mapper/DishMapper.xml}。
     *
     * @param userId       当前登录用户 ID
     * @param restaurantId 饭店 ID，可为 null
     * @return 可用菜品列表；没有时返回空集合
     */
    List<Dish> findEnabled(@Param("userId") Integer userId,
                           @Param("restaurantId") Integer restaurantId);

    /**
     * 新增菜品，默认由 Service 设置 enabled = 1。
     * 自增主键会回填到 {@code dish.id}。
     *
     * @return 受影响行数
     */
    @Insert("INSERT INTO meal_dishes (restaurant_id, name, price) VALUES (#{restaurantId}, #{name}, #{price})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Dish dish);

    /**
     * 启用 / 停用菜品。
     *
     * @param id      菜品 ID
     * @param enabled 1 启用，0 停用
     * @return 受影响行数
     */
    @Update("UPDATE meal_dishes SET enabled = #{enabled} WHERE id = #{id}")
    int updateEnabled(@Param("id") Integer id, @Param("enabled") Integer enabled);

    /**
     * 删除菜品。
     *
     * @param id 菜品 ID
     * @return 受影响行数
     */
    @Delete("DELETE FROM meal_dishes WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}
