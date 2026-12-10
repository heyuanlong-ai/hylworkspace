package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 口算题目视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "口算题目")
public class OralCalcVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "题目ID", example = "1")
    private Long id;

    @Schema(description = "教材ID", example = "3")
    private Long textbookId;

    @Schema(description = "单元ID", example = "3")
    private Long unitId;

    @Schema(description = "算式", example = "4×5")
    private String expression;

    @Schema(description = "答案", example = "20")
    private String answer;

    @Schema(description = "难度：1-易 2-中 3-难", example = "1")
    private Integer difficulty;
}