package com.qianzhipeng.meal.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.common.auth.AuthInterceptor;
import com.qianzhipeng.meal.dto.CreateRestaurantRequest;
import com.qianzhipeng.meal.dto.SuccessResponse;
import com.qianzhipeng.meal.dto.ToggleRequest;
import com.qianzhipeng.meal.entity.Restaurant;
import com.qianzhipeng.meal.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 饭店接口（需登录）。
 * <ul>
 *     <li>GET    /api/meal/restaurants —— 当前用户饭店列表（含菜品数量）</li>
 *     <li>POST   /api/meal/restaurants —— 新增饭店</li>
 *     <li>PUT    /api/meal/restaurants/{id}/toggle —— 启用/停用</li>
 *     <li>DELETE /api/meal/restaurants/{id} —— 删除饭店</li>
 * </ul>
 * userId 由 {@link AuthInterceptor} 校验 token 后写入 request attribute，
 * 这里通过 {@code @RequestAttribute} 直接注入。
 */
@RestController
@RequestMapping("/api/meal/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /**
     * 查询当前用户的饭店列表，附带每家饭店的菜品数量。
     *
     * @param userId 当前登录用户 ID
     * @return 按创建时间倒序排列的饭店列表
     * @throws ApiException 数据库异常时抛出 500
     */
    @GetMapping
    public List<Restaurant> getAll(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId) {
        try {
            return restaurantService.getAll(userId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 新增饭店，默认启用。
     *
     * @param userId  当前登录用户 ID，作为饭店归属
     * @param request 饭店名称
     * @return 新增后的饭店（含自增 ID）
     * @throws ApiException 名称为空等校验失败时抛出 400
     */
    @PostMapping
    public Restaurant create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                             @RequestBody CreateRestaurantRequest request) {
        try {
            return restaurantService.create(userId, request.name());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 启用 / 停用饭店。
     *
     * @param id      饭店 ID
     * @param request enabled 为 true 启用、false 停用
     * @return {@code { success: true }}
     * @throws ApiException 更新失败时抛出 500
     */
    @PutMapping("/{id}/toggle")
    public SuccessResponse toggleEnabled(@PathVariable Integer id, @RequestBody ToggleRequest request) {
        try {
            restaurantService.toggleEnabled(id, request.enabled());
            return new SuccessResponse(true);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 删除饭店；数据库外键级联会同时删除该饭店下的菜品。
     *
     * @param id 饭店 ID
     * @return {@code { success: true }}
     * @throws ApiException 删除失败时抛出 500
     */
    @DeleteMapping("/{id}")
    public SuccessResponse delete(@PathVariable Integer id) {
        try {
            restaurantService.delete(id);
            return new SuccessResponse(true);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
