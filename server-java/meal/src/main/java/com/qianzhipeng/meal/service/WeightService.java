package com.qianzhipeng.meal.service;

import com.qianzhipeng.meal.entity.WeightRecord;
import com.qianzhipeng.meal.mapper.WeightMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * 体重记录业务：列表查询、按天保存（重复提交覆盖）与删除。
 */
@Service
public class WeightService {

    /** 允许的最小体重（kg） */
    private static final BigDecimal MIN_WEIGHT = new BigDecimal("1");

    /** 允许的最大体重（kg） */
    private static final BigDecimal MAX_WEIGHT = new BigDecimal("500");

    private final WeightMapper weightMapper;

    public WeightService(WeightMapper weightMapper) {
        this.weightMapper = weightMapper;
    }

    /**
     * 查询当前用户的全部体重记录。
     *
     * @param userId 当前登录用户 ID
     * @return 按日期升序排列的记录列表
     */
    public List<WeightRecord> getByUserId(Integer userId) {
        return weightMapper.findByUserId(userId);
    }

    /**
     * 保存体重记录：同一天已有记录时覆盖体重。
     *
     * @param userId     当前登录用户 ID
     * @param weight     体重，不能为空，范围 1-500 kg
     * @param recordDate 记录日期，为空时使用今天
     * @return 保存后的完整记录
     * @throws IllegalArgumentException 体重超出范围或日期晚于今天时抛出，由 Controller 转为 400
     */
    public WeightRecord save(Integer userId, BigDecimal weight, LocalDate recordDate) {
        if (weight == null || weight.compareTo(MIN_WEIGHT) < 0 || weight.compareTo(MAX_WEIGHT) > 0) {
            throw new IllegalArgumentException("体重需在 1-500 kg 之间");
        }

        LocalDate date = recordDate == null ? LocalDate.now() : recordDate;
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("日期不能晚于今天");
        }

        // 数据库列为 DECIMAL(5,2)，这里先统一精度，返回值保持一致
        BigDecimal normalized = weight.setScale(2, RoundingMode.HALF_UP);
        weightMapper.upsert(userId, normalized, date);
        return weightMapper.findByUserIdAndDate(userId, date);
    }

    /**
     * 删除当前用户的一条体重记录。
     *
     * @param userId 当前登录用户 ID
     * @param id     记录 ID
     */
    public void delete(Integer userId, Integer id) {
        weightMapper.deleteByIdAndUserId(id, userId);
    }
}
