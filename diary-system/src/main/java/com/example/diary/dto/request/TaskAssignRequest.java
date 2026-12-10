package com.example.diary.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 家长为孩子布置任务请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "家长布置任务请求")
public class TaskAssignRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "目标学生用户ID，家长必填；学生为自己创建任务时可留空", example = "2")
    private Long targetUserId;

    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    @Schema(description = "关联教材ID，可选", example = "3")
    private Long textbookId;

    @Schema(description = "关联课时ID，可选", example = "10")
    private Long lessonId;

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 100, message = "任务标题长度不能超过100个字符")
    @Schema(description = "任务标题", example = "语文第3课《植物妈妈有办法》朗读3遍",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Size(max = 500, message = "任务说明长度不能超过500个字符")
    @Schema(description = "任务说明", example = "生字注音并组词，家长签字")
    private String detail;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "截止日期，为空时默认今天", example = "2026-12-03")
    private LocalDate dueDate;

    @Min(value = 1, message = "优先级取值范围为1-3")
    @Max(value = 3, message = "优先级取值范围为1-3")
    @Schema(description = "优先级：1-高 2-中 3-低", example = "2")
    private Integer priority;

    @Min(value = 1, message = "星星数取值范围为1-5")
    @Max(value = 5, message = "星星数取值范围为1-5")
    @Schema(description = "完成可获得星星数", example = "2")
    private Integer rewardStar;
}