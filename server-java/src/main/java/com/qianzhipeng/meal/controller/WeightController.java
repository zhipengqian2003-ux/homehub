package com.qianzhipeng.meal.controller;

import com.qianzhipeng.common.exception.ApiException;
import com.qianzhipeng.common.auth.AuthInterceptor;
import com.qianzhipeng.meal.dto.CreateWeightRequest;
import com.qianzhipeng.meal.dto.SuccessResponse;
import com.qianzhipeng.meal.entity.WeightRecord;
import com.qianzhipeng.meal.service.WeightService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 体重记录接口（需登录）。
 * <ul>
 *     <li>GET    /api/meal/weights —— 当前用户全部体重记录（按日期升序）</li>
 *     <li>POST   /api/meal/weights —— 新增/更新某天体重（同一天覆盖）</li>
 *     <li>DELETE /api/meal/weights/{id} —— 删除记录</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/meal/weights")
public class WeightController {

    private final WeightService weightService;

    public WeightController(WeightService weightService) {
        this.weightService = weightService;
    }

    /**
     * 查询当前用户的全部体重记录，按日期升序返回。
     *
     * @param userId 当前登录用户 ID
     * @return 体重记录列表
     * @throws ApiException 数据库异常时抛出 500
     */
    @GetMapping
    public List<WeightRecord> getAll(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId) {
        try {
            return weightService.getByUserId(userId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 保存体重记录；同一天重复提交时覆盖原体重。
     *
     * @param userId  当前登录用户 ID
     * @param request 体重与可选日期
     * @return 保存后的记录（含自增 ID）
     * @throws ApiException 体重无效或日期晚于今天时抛出 400
     */
    @PostMapping
    public WeightRecord create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                               @RequestBody CreateWeightRequest request) {
        try {
            return weightService.save(userId, request.weight(), request.recordDate());
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 删除一条体重记录。
     *
     * @param userId 当前登录用户 ID
     * @param id     记录 ID
     * @return {@code { success: true }}
     * @throws ApiException 删除失败时抛出 500
     */
    @DeleteMapping("/{id}")
    public SuccessResponse delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Integer userId,
                                  @PathVariable Integer id) {
        try {
            weightService.delete(userId, id);
            return new SuccessResponse(true);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
