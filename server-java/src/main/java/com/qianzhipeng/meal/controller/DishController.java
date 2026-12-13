package com.qianzhipeng.meal.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.common.auth.AuthInterceptor;
import com.qianzhipeng.meal.dto.CreateDishRequest;
import com.qianzhipeng.meal.dto.SuccessResponse;
import com.qianzhipeng.meal.dto.ToggleRequest;
import com.qianzhipeng.meal.entity.Dish;
import com.qianzhipeng.meal.service.DishService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜品接口（需登录）。
 * <ul>
 *     <li>GET    /api/meal/dishes/enabled?restaurantId= —— 当前用户可用菜品（可选按饭店过滤）</li>
 *     <li>GET    /api/meal/dishes/{restaurantId} —— 某饭店全部菜品（后台）</li>
 *     <li>POST   /api/meal/dishes —— 新增菜品</li>
 *     <li>PUT    /api/meal/dishes/{id}/toggle —— 启用/停用</li>
 *     <li>DELETE /api/meal/dishes/{id} —— 删除菜品</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/meal/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    /**
     * 查询当前用户可用的菜品：菜品与所属饭店都必须启用。
     *
     * @param userId       当前登录用户 ID
     * @param restaurantId 可选；传了则只返回该饭店的菜品
     * @return 可用菜品列表
     * @throws ApiException 数据库异常时抛出 500
     */
    @GetMapping("/enabled")
    public List<Dish> getEnabled(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                                 @RequestParam(value = "restaurantId", required = false) Integer restaurantId) {
        try {
            return dishService.getEnabled(userId, restaurantId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 后台：查询某饭店下的全部菜品（包含已停用的）。
     *
     * @param restaurantId 饭店 ID
     * @return 菜品列表
     * @throws ApiException 数据库异常时抛出 500
     */
    @GetMapping("/{restaurantId}")
    public List<Dish> getByRestaurantId(@PathVariable Integer restaurantId) {
        try {
            return dishService.getByRestaurantId(restaurantId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 新增菜品，默认启用。
     *
     * @param request 所属饭店 ID、菜名、价格
     * @return 新增后的菜品（含自增 ID）
     * @throws ApiException 菜名为空或价格无效时抛出 400
     */
    @PostMapping
    public Dish create(@RequestBody CreateDishRequest request) {
        try {
            return dishService.create(request.restaurantId(), request.name(), request.price());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 启用 / 停用菜品。
     *
     * @param id      菜品 ID
     * @param request enabled 为 true 启用、false 停用
     * @return {@code { success: true }}
     * @throws ApiException 更新失败时抛出 500
     */
    @PutMapping("/{id}/toggle")
    public SuccessResponse toggleEnabled(@PathVariable Integer id, @RequestBody ToggleRequest request) {
        try {
            dishService.toggleEnabled(id, request.enabled());
            return new SuccessResponse(true);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 删除菜品。
     *
     * @param id 菜品 ID
     * @return {@code { success: true }}
     * @throws ApiException 删除失败时抛出 500
     */
    @DeleteMapping("/{id}")
    public SuccessResponse delete(@PathVariable Integer id) {
        try {
            dishService.delete(id);
            return new SuccessResponse(true);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
