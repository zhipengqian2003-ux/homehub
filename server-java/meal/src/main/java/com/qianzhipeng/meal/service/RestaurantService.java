package com.qianzhipeng.meal.service;

import com.qianzhipeng.meal.entity.Restaurant;
import com.qianzhipeng.meal.mapper.RestaurantMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 饭店业务。
 * <p>
 * 列表按 userId 过滤；启停和删除按饭店 ID 操作，权限与状态码行为
 * 与原 Node 后端保持一致。
 */
@Service
public class RestaurantService {

    private final RestaurantMapper restaurantMapper;

    public RestaurantService(RestaurantMapper restaurantMapper) {
        this.restaurantMapper = restaurantMapper;
    }

    /**
     * 查询当前用户的全部饭店，并附带每家饭店的菜品数量。
     *
     * @param userId 当前登录用户 ID
     * @return 按创建时间倒序排列的饭店列表
     */
    public List<Restaurant> getAll(Integer userId) {
        return restaurantMapper.findAllByUserId(userId);
    }

    /**
     * 新增饭店：名称去除首尾空格，默认启用。
     *
     * @param userId 所属用户 ID
     * @param name   饭店名称，不能为空
     * @return 新增后的饭店（含自增 ID）
     * @throws IllegalArgumentException 名称为空时抛出，由 Controller 转为 400
     */
    public Restaurant create(Integer userId, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("饭店名称不能为空");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setUserId(userId);
        restaurant.setName(name.trim());
        restaurant.setEnabled(1);
        restaurantMapper.insert(restaurant);
        return restaurant;
    }

    /**
     * 启用 / 停用饭店。
     *
     * @param id      饭店 ID
     * @param enabled true 启用，false 或 null 停用
     */
    public void toggleEnabled(Integer id, Boolean enabled) {
        restaurantMapper.updateEnabled(id, Boolean.TRUE.equals(enabled) ? 1 : 0);
    }

    /**
     * 删除饭店；数据库外键级联会同时删除该饭店下的菜品。
     *
     * @param id 饭店 ID
     */
    public void delete(Integer id) {
        restaurantMapper.deleteById(id);
    }
}
