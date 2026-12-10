package com.example.diary.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 更新学习任务请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "更新学习任务请求")
public class TaskUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    /**
     * 任务标题
     */
    @NotBlank(message = "任务标题不能为空")
    @Size(max = 100, message = "任务标题长度不能超过100个字符")
    @Schema(description = "任务标题", example = "数学练习册 P12", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    /**
     * 任务说明
     */
    @Size(max = 500, message = "任务说明长度不能超过500个字符")
    @Schema(description = "任务说明", example = "两位数加法，共 20 题")
    private String detail;

    /**
     * 截止日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "截止日期", example = "2026-12-02")
    private LocalDate dueDate;

    /**
     * 优先级：1-高 2-中 3-低
     */
    @Min(value = 1, message = "优先级取值范围为1-3")
    @Max(value = 3, message = "优先级取值范围为1-3")
    @Schema(description = "优先级：1-高 2-中 3-低", example = "2")
    private Integer priority;

    /**
     * 完成可获得星星数
     */
    @Min(value = 1, message = "星星数取值范围为1-5")
    @Max(value = 5, message = "星星数取值范围为1-5")
    @Schema(description = "完成可获得星星数", example = "1")
    private Integer rewardStar;
}