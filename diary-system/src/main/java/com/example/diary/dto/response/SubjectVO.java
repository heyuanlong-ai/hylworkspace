package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 学科视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "学科信息")
public class SubjectVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long id;

    /**
     * 学科名称
     */
    @Schema(description = "学科名称", example = "数学")
    private String name;

    /**
     * 主题色
     */
    @Schema(description = "主题色", example = "#4f8cff")
    private String color;

    /**
     * 图标
     */
    @Schema(description = "图标", example = "🔢")
    private String icon;

    /**
     * 排序号
     */
    @Schema(description = "排序号", example = "20")
    private Integer sort;
}