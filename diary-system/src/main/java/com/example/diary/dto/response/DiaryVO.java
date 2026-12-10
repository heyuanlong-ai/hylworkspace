package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日记视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "日记视图对象")
public class DiaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日记ID
     */
    @Schema(description = "日记ID", example = "1")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    /**
     * 日记标题
     */
    @Schema(description = "日记标题", example = "今天的心情")
    private String title;

    /**
     * 日记内容
     */
    @Schema(description = "日记内容", example = "今天天气真好...")
    private String content;

    /**
     * 心情标签
     */
    @Schema(description = "心情标签", example = "1")
    private Integer mood;

    /**
     * 天气
     */
    @Schema(description = "天气", example = "晴")
    private String weather;

    /**
     * 今日完成的工作
     */
    @Schema(description = "今日完成的工作", example = "上午评审需求，下午完成登录接口开发")
    private String workDone;

    /**
     * 明日计划
     */
    @Schema(description = "明日计划", example = "补充接口单元测试")
    private String planNext;

    /**
     * 投入工时（小时）
     */
    @Schema(description = "投入工时（小时）", example = "8.0")
    private BigDecimal hours;

    /**
     * 标签，多个用英文逗号分隔
     */
    @Schema(description = "标签，多个用英文逗号分隔", example = "开发,联调")
    private String tags;

    /**
     * 是否置顶
     */
    @Schema(description = "是否置顶", example = "0")
    private Integer isTop;

    /**
     * 学习日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "学习日期", example = "2026-12-02")
    private LocalDate logDate;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    /**
     * 学习时长（分钟）
     */
    @Schema(description = "学习时长（分钟）", example = "40")
    private Integer studyMinutes;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}