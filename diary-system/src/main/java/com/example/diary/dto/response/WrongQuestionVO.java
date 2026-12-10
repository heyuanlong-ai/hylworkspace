package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 口算错题视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "口算错题")
public class WrongQuestionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "算式", example = "38÷5")
    private String expression;

    @Schema(description = "正确答案", example = "7余3")
    private String answer;

    @Schema(description = "难度：1-易 2-中 3-难", example = "2")
    private Integer difficulty;

    @Schema(description = "累计答错次数", example = "3")
    private Integer wrongCount;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "最近一次答错日期", example = "2026-12-03")
    private LocalDate lastPracticeDate;
}