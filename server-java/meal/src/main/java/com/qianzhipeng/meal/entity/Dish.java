package com.qianzhipeng.meal.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品实体，对应 {@code dishes} 表。
 * 通过 {@link JsonProperty} 把驼峰字段输出为前端使用的 snake_case 字段。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Dish {

    /** 主键，数据库自增 */
    private Integer id;

    /** 所属饭店 ID，响应字段为 restaurant_id */
    @JsonProperty("restaurant_id")
    private Integer restaurantId;

    /** 菜名 */
    private String name;

    /** 价格，使用 BigDecimal 避免浮点精度问题 */
    private BigDecimal price;

    /** 1 启用 / 0 停用，与 Node(mysql2) 返回的数字保持一致 */
    private Integer enabled;

    /** 创建时间，响应字段为 created_at */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /** 关联查询时返回所属饭店名称；普通查询为 null 时不输出 */
    @JsonProperty("restaurant_name")
    private String restaurantName;
}
