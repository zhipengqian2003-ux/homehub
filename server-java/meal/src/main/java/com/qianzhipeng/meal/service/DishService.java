package com.qianzhipeng.meal.service;

import com.qianzhipeng.meal.entity.Dish;
import com.qianzhipeng.meal.mapper.DishMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品业务：后台列表、前端可用菜品查询、新增、启停与删除。
 */
@Service
public class DishService {

    private final DishMapper dishMapper;

    public DishService(DishMapper dishMapper) {
        this.dishMapper = dishMapper;
    }

    /**
     * 后台：查询某饭店下的全部菜品（包含已停用的）。
     *
     * @param restaurantId 饭店 ID
     * @return 按创建时间倒序排列的菜品列表
     */
    public List<Dish> getByRestaurantId(Integer restaurantId) {
        return dishMapper.findByRestaurantId(restaurantId);
    }

    /**
     * 查询当前用户可用的菜品（菜品与饭店都必须启用）。
     *
     * @param userId       当前登录用户 ID
     * @param restaurantId 可选；为空时返回所有饭店的可用菜品
     * @return 可用菜品列表
     */
    public List<Dish> getEnabled(Integer userId, Integer restaurantId) {
        return dishMapper.findEnabled(userId, restaurantId);
    }

    /**
     * 新增菜品：校验菜名与价格，默认启用。
     *
     * @param restaurantId 所属饭店 ID
     * @param name         菜名，不能为空
     * @param price        价格，不能为负数
     * @return 新增后的菜品（含自增 ID）
     * @throws IllegalArgumentException 菜名为空或价格无效时抛出，由 Controller 转为 400
     */
    public Dish create(Integer restaurantId, String name, BigDecimal price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("菜名不能为空");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("价格无效");
        }

        Dish dish = new Dish();
        dish.setRestaurantId(restaurantId);
        dish.setName(name.trim());
        dish.setPrice(price);
        dish.setEnabled(1);
        dishMapper.insert(dish);
        return dish;
    }

    /**
     * 启用 / 停用菜品。
     *
     * @param id      菜品 ID
     * @param enabled true 启用，false 或 null 停用
     */
    public void toggleEnabled(Integer id, Boolean enabled) {
        dishMapper.updateEnabled(id, Boolean.TRUE.equals(enabled) ? 1 : 0);
    }

    /**
     * 删除菜品。
     *
     * @param id 菜品 ID
     */
    public void delete(Integer id) {
        dishMapper.deleteById(id);
    }
}
