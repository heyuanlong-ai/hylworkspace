package com.example.diary.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 教资背诵追踪更新请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资背诵追踪更新请求")
public class ExamRecallUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 首背日期，为空表示不修改
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "首背日期", example = "2026-12-06")
    private LocalDate firstDate;

    /**
     * 第2天复盘日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第2天复盘日期", example = "2026-12-08")
    private LocalDate review2Date;

    /**
     * 第4天复盘日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第4天复盘日期", example = "2026-12-10")
    private LocalDate review4Date;

    /**
     * 第7天复盘日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "第7天复盘日期", example = "2026-12-13")
    private LocalDate review7Date;

    /**
     * 掌握度：A/B/C
     */
    @Pattern(regexp = "^[ABC]$", message = "掌握度只能是 A/B/C")
    @Schema(description = "掌握度：A/B/C", example = "B")
    private String mastery;

    /**
     * 备注
     */
    @Size(max = 300, message = "备注最多300字")
    @Schema(description = "备注", example = "只记住关键词，需要再默写")
    private String note;
}