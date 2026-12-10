package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 按月统计视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "按月统计")
public class MonthStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 月份，格式 yyyy-MM
     */
    @Schema(description = "月份，格式 yyyy-MM", example = "2024-01")
    private String month;

    /**
     * 当月日记数量
     */
    @Schema(description = "当月日记数量", example = "12")
    private Long count;

    /**
     * 当月累计工时（小时）
     */
    @Schema(description = "当月累计工时（小时）", example = "96.0")
    private BigDecimal hours;
}