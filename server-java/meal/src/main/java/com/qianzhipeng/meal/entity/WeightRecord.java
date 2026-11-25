package com.qianzhipeng.meal.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体重记录实体，对应 {@code weight_records} 表。
 * 每个用户每天最多一条记录（由数据库唯一键保证），
 * 通过 {@link JsonProperty} 把驼峰字段输出为前端使用的 snake_case 字段。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeightRecord {

    /** 主键，数据库自增 */
    private Integer id;

    /** 所属用户 ID，响应字段为 user_id */
    @JsonProperty("user_id")
    private Integer userId;

    /** 体重（kg），保留两位小数 */
    private BigDecimal weight;

    /** 记录日期，响应字段为 record_date，格式 yyyy-MM-dd */
    @JsonProperty("record_date")
    private LocalDate recordDate;

    /** 创建时间，响应字段为 created_at */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
