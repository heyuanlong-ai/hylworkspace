package com.example.diary.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 教资模考记录更新请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资模考记录更新请求")
public class ExamMockUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 考试日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "考试日期", example = "2027-01-16")
    private LocalDate examDate;

    /**
     * 科一得分
     */
    @DecimalMin(value = "0.0", message = "科一得分不能为负数")
    @DecimalMax(value = "150.0", message = "科一得分不能超过150")
    @Schema(description = "科一得分", example = "92")
    private BigDecimal score1;

    /**
     * 科二得分
     */
    @DecimalMin(value = "0.0", message = "科二得分不能为负数")
    @DecimalMax(value = "150.0", message = "科二得分不能超过150")
    @Schema(description = "科二得分", example = "88")
    private BigDecimal score2;

    /**
     * 大题是否手写：0-否 1-是
     */
    @Min(value = 0, message = "手写标记只能是 0/1")
    @Max(value = 1, message = "手写标记只能是 0/1")
    @Schema(description = "大题是否手写：0-否 1-是", example = "1")
    private Integer handwritten;

    /**
     * 主要问题（丢分点）
     */
    @Size(max = 500, message = "主要问题最多500字")
    @Schema(description = "主要问题（丢分点）", example = "材料题答题结构不完整")
    private String problem;

    /**
     * 下一步动作
     */
    @Size(max = 500, message = "下一步动作最多500字")
    @Schema(description = "下一步动作", example = "重背德育原则 + 写2篇材料题模板")
    private String nextAction;
}