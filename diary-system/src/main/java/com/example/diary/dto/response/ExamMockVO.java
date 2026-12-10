package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 教资模考记录视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资模考记录")
public class ExamMockVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "模考ID", example = "1")
    private Long id;

    @Schema(description = "序号", example = "1")
    private Integer seq;

    @Schema(description = "类型：真题/模考", example = "真题")
    private String mockType;

    @Schema(description = "卷别 / 内容", example = "近5年真题·科一 第1套")
    private String paper;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "考试日期", example = "2027-01-16")
    private LocalDate examDate;

    @Schema(description = "科一得分", example = "92")
    private BigDecimal score1;

    @Schema(description = "科二得分", example = "88")
    private BigDecimal score2;

    @Schema(description = "大题是否手写：0-否 1-是", example = "1")
    private Integer handwritten;

    @Schema(description = "主要问题（丢分点）", example = "材料题答题结构不完整")
    private String problem;

    @Schema(description = "下一步动作", example = "重背德育原则")
    private String nextAction;
}