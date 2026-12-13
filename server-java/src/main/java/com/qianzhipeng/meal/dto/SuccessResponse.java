package com.qianzhipeng.meal.dto;

/**
 * 通用成功响应：{@code { success: true }}，用于启用/停用、删除等无数据返回的操作。
 */
public record SuccessResponse(
        /** 固定为 true，表示操作成功 */
        boolean success) {
}
