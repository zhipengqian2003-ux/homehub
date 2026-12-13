package com.qianzhipeng.meal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增 / 更新体重记录请求体。
 * 日期字段前端传 {@code record_date}，不传时由后端使用当天日期。
 */
public record CreateWeightRequest(
        /** 体重（kg），必填，范围 1-500 */
        BigDecimal weight,
        /** 记录日期，格式 yyyy-MM-dd，可为空 */
        @JsonProperty("record_date") LocalDate recordDate) {
}
