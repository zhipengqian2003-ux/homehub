package com.qianzhipeng.meal.service;

import com.qianzhipeng.meal.entity.Dish;
import com.qianzhipeng.meal.entity.Restaurant;
import com.qianzhipeng.meal.mapper.DishMapper;
import com.qianzhipeng.meal.mapper.RestaurantMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 抽奖业务：只从当前用户「已启用」的饭店/菜品中随机抽取一个。
 * <p>
 * 使用 {@link ThreadLocalRandom} 而不是共享的 {@code Random}：
 * 线程安全、并发下没有锁竞争，适合 Web 请求按线程执行的场景。
 */
@Service
public class LotteryService {

    private final RestaurantMapper restaurantMapper;
    private final DishMapper dishMapper;

    public LotteryService(RestaurantMapper restaurantMapper, DishMapper dishMapper) {
        this.restaurantMapper = restaurantMapper;
        this.dishMapper = dishMapper;
    }

    /**
     * 随机抽取一个已启用的饭店。
     *
     * @param userId 当前登录用户 ID
     * @return 随机选中的饭店
     * @throws IllegalArgumentException 没有可用饭店时抛出，由 Controller 转为 404
     */
    public Restaurant pickRestaurant(Integer userId) {
        List<Restaurant> restaurants = restaurantMapper.findEnabledByUserId(userId);
        if (restaurants.isEmpty()) {
            throw new IllegalArgumentException("没有可用的饭店，请先在后台添加并启用");
        }
        // 从候选列表中均匀随机取一个下标
        return restaurants.get(ThreadLocalRandom.current().nextInt(restaurants.size()));
    }

    /**
     * 随机抽取一个可用菜品（菜品与所属饭店都必须启用）。
     *
     * @param userId       当前登录用户 ID
     * @param restaurantId 可选；不为空时只在该饭店内抽取
     * @return 随机选中的菜品
     * @throws IllegalArgumentException 没有可用菜品时抛出，由 Controller 转为 404
     */
    public Dish pickDish(Integer userId, Integer restaurantId) {
        List<Dish> dishes = dishMapper.findEnabled(userId, restaurantId);
        if (dishes.isEmpty()) {
            throw new IllegalArgumentException("没有可用的菜品，请先在后台添加并启用");
        }
        return dishes.get(ThreadLocalRandom.current().nextInt(dishes.size()));
    }
}
