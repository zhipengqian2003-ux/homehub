package com.qianzhipeng.meal.mapper;

import com.qianzhipeng.meal.entity.WeightRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 体重记录表 {@code weight_records} 的持久层。
 * <p>
 * 单表操作全部使用注解；同一用户同一天重复提交时通过
 * {@code ON DUPLICATE KEY UPDATE} 覆盖体重值。
 */
@Mapper
public interface WeightMapper {

    /**
     * 查询某用户的全部体重记录，按日期升序排列（方便前端直接画折线图）。
     *
     * @param userId 当前登录用户 ID
     * @return 按 record_date 升序排列的记录列表
     */
    @Select("""
            SELECT id, user_id, weight, record_date, created_at
            FROM meal_weight_records
            WHERE user_id = #{userId}
            ORDER BY record_date ASC
            """)
    List<WeightRecord> findByUserId(@Param("userId") Integer userId);

    /**
     * 查询某用户某一天的记录，用于保存后回填完整数据。
     *
     * @param userId     当前登录用户 ID
     * @param recordDate 记录日期
     * @return 对应记录；不存在时返回 null
     */
    @Select("""
            SELECT id, user_id, weight, record_date, created_at
            FROM meal_weight_records
            WHERE user_id = #{userId} AND record_date = #{recordDate}
            """)
    WeightRecord findByUserIdAndDate(@Param("userId") Integer userId,
                                     @Param("recordDate") LocalDate recordDate);

    /**
     * 新增或更新体重记录：依赖唯一键 (user_id, record_date)，
     * 同一天再次保存时只更新体重，保留原始创建时间。
     *
     * @return 受影响行数（MySQL 对 update 分支返回 2）
     */
    @Insert("""
            INSERT INTO meal_weight_records (user_id, weight, record_date)
            VALUES (#{userId}, #{weight}, #{recordDate})
            ON DUPLICATE KEY UPDATE weight = #{weight}
            """)
    int upsert(@Param("userId") Integer userId,
               @Param("weight") BigDecimal weight,
               @Param("recordDate") LocalDate recordDate);

    /**
     * 删除记录；同时限定 user_id，避免删除其他用户的数据。
     *
     * @param id     记录 ID
     * @param userId 当前登录用户 ID
     * @return 受影响行数
     */
    @Delete("DELETE FROM meal_weight_records WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);
}
