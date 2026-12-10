package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 教资备考资料视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资备考资料")
public class ExamMaterialVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "资料ID", example = "1")
    private Long id;

    @Schema(description = "序号", example = "1")
    private Integer seq;

    @Schema(description = "类别：免费/必买/可选/不买", example = "免费")
    private String category;

    @Schema(description = "资料名称", example = "考试大纲（科一+科二）")
    private String name;

    @Schema(description = "用途", example = "核对讲义是否过时")
    private String purpose;

    @Schema(description = "获取渠道", example = "ntce.neea.edu.cn → 资料下载")
    private String channel;

    @Schema(description = "参考价下限（元）", example = "20")
    private BigDecimal priceMin;

    @Schema(description = "参考价上限（元）", example = "50")
    private BigDecimal priceMax;

    @Schema(description = "状态：待办/已办", example = "待办")
    private String status;

    @Schema(description = "备注", example = "今天就下")
    private String note;
}