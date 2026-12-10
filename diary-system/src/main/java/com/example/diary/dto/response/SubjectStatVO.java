package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 学科学习统计视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "学科学习统计")
public class SubjectStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    /**
     * 学科名称
     */
    @Schema(description = "学科名称", example = "数学")
    private String subjectName;

    /**
     * 学科主题色
     */
    @Schema(description = "学科主题色", example = "#4f8cff")
    private String subjectColor;

    /**
     * 累计学习分钟数
     */
    @Schema(description = "累计学习分钟数", example = "120")
    private Long minutes;

    /**
     * 日志篇数
     */
    @Schema(description = "日志篇数", example = "6")
    private Long count;
}