package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 更新日记请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "更新日记请求")
public class DiaryUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日记ID
     */
    @NotNull(message = "日记ID不能为空")
    @Schema(description = "日记ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * 日记标题
     */
    @NotBlank(message = "日记标题不能为空")
    @Size(max = 100, message = "日记标题长度不能超过100个字符")
    @Schema(description = "日记标题", example = "更新后的标题")
    private String title;

    /**
     * 日记内容
     */
    @NotBlank(message = "日记内容不能为空")
    @Size(max = 5000, message = "日记内容长度不能超过5000个字符")
    @Schema(description = "日记内容", example = "更新后的内容...")
    private String content;

    /**
     * 心情标签：1-开心 2-平静 3-难过 4-愤怒 5-其他
     */
    @Min(value = 1, message = "心情标签取值范围为1-5")
    @Max(value = 5, message = "心情标签取值范围为1-5")
    @Schema(description = "心情标签：1-开心 2-平静 3-难过 4-愤怒 5-其他", example = "2")
    private Integer mood;

    /**
     * 天气
     */
    @Size(max = 20, message = "天气描述长度不能超过20个字符")
    @Schema(description = "天气", example = "多云")
    private String weather;

    /**
     * 今日完成的工作
     */
    @Size(max = 2000, message = "今日完成的工作长度不能超过2000个字符")
    @Schema(description = "今日完成的工作", example = "上午评审需求，下午完成登录接口开发")
    private String workDone;

    /**
     * 明日计划
     */
    @Size(max = 2000, message = "明日计划长度不能超过2000个字符")
    @Schema(description = "明日计划", example = "补充接口单元测试")
    private String planNext;

    /**
     * 投入工时（小时）
     */
    @DecimalMin(value = "0.0", message = "投入工时不能为负数")
    @DecimalMax(value = "24.0", message = "投入工时不能超过24小时")
    @Schema(description = "投入工时（小时）", example = "8.0")
    private BigDecimal hours;

    /**
     * 标签，多个用英文逗号分隔
     */
    @Size(max = 100, message = "标签长度不能超过100个字符")
    @Schema(description = "标签，多个用英文逗号分隔", example = "开发,联调")
    private String tags;

    /**
     * 是否置顶：0-否 1-是
     */
    @Min(value = 0, message = "是否置顶只能为0或1")
    @Max(value = 1, message = "是否置顶只能为0或1")
    @Schema(description = "是否置顶：0-否 1-是", example = "0")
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
    @Min(value = 0, message = "学习时长不能为负数")
    @Max(value = 1440, message = "学习时长不能超过1440分钟")
    @Schema(description = "学习时长（分钟）", example = "40")
    private Integer studyMinutes;
}