package com.qianzhipeng.meal.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.common.auth.AuthInterceptor;
import com.qianzhipeng.meal.entity.Dish;
import com.qianzhipeng.meal.entity.Restaurant;
import com.qianzhipeng.meal.service.LotteryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 抽奖接口（需登录）。
 * <ul>
 *     <li>GET /api/meal/lottery/restaurant —— 随机抽一个已启用的饭店</li>
 *     <li>GET /api/meal/lottery/dish?restaurantId= —— 随机抽一个可用菜品</li>
 * </ul>
 * 随机逻辑在 {@link LotteryService} 中；Controller 只负责调用与状态码转换。
 * 为了与原 Express 版保持一致，抽奖过程中的异常统一返回 404。
 */
@RestController
@RequestMapping("/api/meal/lottery")
public class LotteryController {

    private final LotteryService lotteryService;

    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    /**
     * 随机抽取当前用户的一个已启用饭店。
     *
     * @param userId 当前登录用户 ID
     * @return 随机选中的饭店
     * @throws ApiException 没有可用饭店时抛出 404（与原 Node 行为一致）
     */
    @GetMapping("/restaurant")
    public Restaurant pickRestaurant(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId) {
        try {
            return lotteryService.pickRestaurant(userId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * 随机抽取一个可用菜品；传 restaurantId 时只在该饭店内抽取。
     *
     * @param userId       当前登录用户 ID
     * @param restaurantId 可选，饭店 ID
     * @return 随机选中的菜品
     * @throws ApiException 没有可用菜品时抛出 404（与原 Node 行为一致）
     */
    @GetMapping("/dish")
    public Dish pickDish(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                         @RequestParam(value = "restaurantId", required = false) Integer restaurantId) {
        try {
            return lotteryService.pickDish(userId, restaurantId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
