package com.qianzhipeng.meal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * 新增菜品请求体，前端字段为 {@code restaurant_id}。
 */
public record CreateDishRequest(
        /** 所属饭店 ID，对应 JSON 字段 restaurant_id */
        @JsonProperty("restaurant_id") Integer restaurantId,
        /** 菜名，不能为空 */
        String name,
        /** 价格，不能为负数 */
        BigDecimal price) {
}
