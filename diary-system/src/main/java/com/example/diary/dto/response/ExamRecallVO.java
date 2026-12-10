package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 教资背诵追踪视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资背诵追踪")
public class ExamRecallVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "背诵ID", example = "1")
    private Long id;

    @Schema(description = "序号", example = "1")
    private Integer seq;

    @Schema(description = "模块", example = "教育基础")
    private String module;

    @Schema(description = "背诵要点", example = "教育的本质属性")
    private String content;

    @Schema(description = "建议首背周", example = "第1周")
    private String suggestWeek;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "首背日期", example = "2026-12-06")
    private LocalDate firstDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第2天复盘日期", example = "2026-12-08")
    private LocalDate review2Date;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第4天复盘日期", example = "2026-12-10")
    private LocalDate review4Date;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第7天复盘日期", example = "2026-12-13")
    private LocalDate review7Date;

    @Schema(description = "掌握度：A/B/C", example = "B")
    private String mastery;

    @Schema(description = "备注", example = "只记住关键词")
    private String note;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "下一次应复习日期（为空表示已全部复习完）", example = "2026-12-08")
    private LocalDate nextReviewDate;

    @Schema(description = "今天是否需要复习", example = "true")
    private Boolean reviewDue;

    @Schema(description = "下一次复习是第几轮（第2天/第4天/第7天）", example = "第2天")
    private String nextReviewStage;

    @Schema(description = "是否已完成全部三轮复习", example = "false")
    private Boolean finished;
}