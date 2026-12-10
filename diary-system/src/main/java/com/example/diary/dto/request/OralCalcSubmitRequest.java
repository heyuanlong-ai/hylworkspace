package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 提交口算练习结果请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "提交口算练习结果请求")
public class OralCalcSubmitRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "教材ID不能为空")
    @Schema(description = "教材ID", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long textbookId;

    @Schema(description = "单元ID", example = "3")
    private Long unitId;

    @Schema(description = "课时ID", example = "10")
    private Long lessonId;

    @Min(value = 1, message = "总题数至少为1")
    @Schema(description = "总题数", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer total;

    @Min(value = 0, message = "正确题数不能为负数")
    @Schema(description = "正确题数", example = "9", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer correct;

    @Min(value = 0, message = "用时不能为负数")
    @Schema(description = "用时（秒）", example = "180")
    private Integer durationSeconds;

    @Size(max = 500, message = "错题内容长度不能超过500个字符")
    @Schema(description = "错题算式，多个用英文逗号分隔", example = "38÷9,50÷8")
    private String wrongList;
}