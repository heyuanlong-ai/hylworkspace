package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 教资备考计划视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资备考计划")
public class ExamPlanVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "计划ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "3")
    private Long userId;

    @Schema(description = "第几天", example = "1")
    private Integer seq;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "计划日期", example = "2026-12-02")
    private LocalDate planDate;

    @Schema(description = "星期", example = "周三")
    private String weekday;

    @Schema(description = "阶段", example = "阶段1 基础筑基")
    private String stage;

    @Schema(description = "科目", example = "科一")
    private String subject;

    @Schema(description = "当日任务", example = "【科一】职业理念·教育观")
    private String content;

    @Schema(description = "计划时长（小时）", example = "1.5")
    private BigDecimal planHours;

    @Schema(description = "状态：0-未开始 1-完成 2-未完成", example = "1")
    private Integer done;

    @Schema(description = "实际时长（小时）", example = "1.5")
    private BigDecimal actualHours;

    @Schema(description = "复盘笔记 / 卡点", example = "教育观三条已背熟")
    private String note;

    @Schema(description = "是否为补打卡（计划日期早于今天且已打卡）", example = "false")
    private Boolean makeup;
}