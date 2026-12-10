package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 教资备考进度看板视图对象
 * 对应 Excel 01_总览 的统计公式
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资备考进度看板")
public class ExamOverviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "计划打卡总天数", example = "102")
    private Integer planDays;

    @Schema(description = "已完成天数", example = "12")
    private Integer doneDays;

    @Schema(description = "标记未完成天数", example = "2")
    private Integer missDays;

    @Schema(description = "尚未打卡天数", example = "88")
    private Integer todoDays;

    @Schema(description = "完成率（百分比，0-100）", example = "11.76")
    private Double rate;

    @Schema(description = "科一计划天数", example = "44")
    private Integer subject1Total;

    @Schema(description = "科一完成天数", example = "6")
    private Integer subject1Done;

    @Schema(description = "科二计划天数", example = "43")
    private Integer subject2Total;

    @Schema(description = "科二完成天数", example = "5")
    private Integer subject2Done;

    @Schema(description = "复盘/模考计划天数", example = "14")
    private Integer reviewTotal;

    @Schema(description = "复盘/模考完成天数", example = "1")
    private Integer reviewDone;

    @Schema(description = "计划总时长（小时）", example = "153.0")
    private Double planHours;

    @Schema(description = "累计实际时长（小时）", example = "18.5")
    private Double actualHours;

    @Schema(description = "模考记录总条数", example = "10")
    private Integer mockTotal;

    @Schema(description = "已填写的模考条数", example = "3")
    private Integer mockDone;

    @Schema(description = "背诵要点总数", example = "40")
    private Integer recallTotal;

    @Schema(description = "已开始背诵的条数", example = "8")
    private Integer recallDone;

    @Schema(description = "今日应复习的背诵条数", example = "3")
    private Integer recallDue;

    @Schema(description = "今天是计划的第几天", example = "1")
    private Integer todaySeq;

    @Schema(description = "今天所处阶段", example = "阶段1 基础筑基")
    private String todayStage;

    @Schema(description = "距笔试还有多少天", example = "101")
    private Integer daysLeft;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "笔试日期", example = "2027-03-13")
    private LocalDate examDate;
}