package com.qianzhipeng.meal.dto;

/**
 * 新增饭店请求体，对应前端提交的 {@code { name }}。
 */
public record CreateRestaurantRequest(
        /** 饭店名称，不能为空 */
        String name) {
}
