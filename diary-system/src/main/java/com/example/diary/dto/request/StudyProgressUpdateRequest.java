package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新课时学习进度请求DTO
 * 家长可代孩子修改进度，操作人会被记录到 operatorId
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "更新课时学习进度请求")
public class StudyProgressUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "课时ID不能为空")
    @Schema(description = "课时ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long lessonId;

    @Min(value = 0, message = "学习状态取值范围为0-3")
    @Max(value = 3, message = "学习状态取值范围为0-3")
    @Schema(description = "学习状态：0-未学 1-在学 2-已学 3-已掌握", example = "2")
    private Integer status;

    @Schema(description = "掌握度：A/B/C", example = "B")
    private String mastery;

    @Min(value = 0, message = "学习分钟不能为负数")
    @Schema(description = "本次新增学习分钟（累加到已有分钟）", example = "20")
    private Integer studyMinutes;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注", example = "朗读熟练，字词默写全对")
    private String note;
}