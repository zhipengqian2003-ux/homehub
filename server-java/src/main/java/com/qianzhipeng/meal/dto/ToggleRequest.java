package com.qianzhipeng.meal.dto;

/**
 * 启用 / 停用请求体，对应前端提交的 {@code { enabled: true|false }}。
 */
public record ToggleRequest(
        /** true 启用，false 停用 */
        Boolean enabled) {
}
