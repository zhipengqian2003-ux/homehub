package com.qianzhipeng.meal.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 饭店实体，对应 {@code restaurants} 表。
 * 通过 {@link JsonProperty} 把驼峰字段输出为前端使用的 snake_case 字段。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Restaurant {

    /** 主键，数据库自增 */
    private Integer id;

    /** 所属用户 ID，响应字段为 user_id */
    @JsonProperty("user_id")
    private Integer userId;

    /** 饭店名称 */
    private String name;

    /** 1 启用 / 0 停用，与 Node(mysql2) 返回的数字保持一致 */
    private Integer enabled;

    /** 创建时间，响应字段为 created_at */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /** 菜品数量，仅列表查询时返回；为 null 时不会输出到 JSON */
    @JsonProperty("dish_count")
    private Long dishCount;
}
