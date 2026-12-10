package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 日记统计视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "日记统计数据")
public class DiaryStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日记总数
     */
    @Schema(description = "日记总数", example = "128")
    private Long totalCount;

    /**
     * 累计工时（小时）
     */
    @Schema(description = "累计工时（小时）", example = "1024.5")
    private BigDecimal totalHours;

    /**
     * 按月统计
     */
    @Schema(description = "按月统计")
    private List<MonthStatVO> monthStats;

    /**
     * 标签统计
     */
    @Schema(description = "标签统计")
    private List<TagStatVO> tagStats;

    /**
     * 今日学习分钟数
     */
    @Schema(description = "今日学习分钟数", example = "65")
    private Long todayStudyMinutes;

    /**
     * 本周学习分钟数（周一至今）
     */
    @Schema(description = "本周学习分钟数", example = "320")
    private Long weekStudyMinutes;

    /**
     * 累计学习分钟数
     */
    @Schema(description = "累计学习分钟数", example = "1860")
    private Long totalStudyMinutes;

    /**
     * 今日任务总数
     */
    @Schema(description = "今日任务总数", example = "5")
    private Long todayTaskTotal;

    /**
     * 今日已完成任务数
     */
    @Schema(description = "今日已完成任务数", example = "3")
    private Long todayTaskDone;

    /**
     * 累计获得的星星数
     */
    @Schema(description = "累计获得的星星数", example = "42")
    private Long starCount;

    /**
     * 连续打卡天数
     */
    @Schema(description = "连续打卡天数", example = "7")
    private Long streakDays;

    /**
     * 学科学习统计
     */
    @Schema(description = "学科学习统计")
    private List<SubjectStatVO> subjectStats;
}