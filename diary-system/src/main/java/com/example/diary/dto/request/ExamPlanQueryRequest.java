package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 教资备考计划分页查询请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资备考计划分页查询请求")
public class ExamPlanQueryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private Long current;

    /**
     * 每页条数
     */
    @Schema(description = "每页条数", example = "20")
    private Long size;

    /**
     * 阶段，为空查全部
     */
    @Schema(description = "阶段，如 阶段1 基础筑基", example = "阶段1 基础筑基")
    private String stage;

    /**
     * 科目，为空查全部
     */
    @Schema(description = "科目：科一/科二/复盘·模考/笔试", example = "科一")
    private String subject;

    /**
     * 状态：0-未开始 1-完成 2-未完成，为空查全部
     */
    @Schema(description = "状态：0-未开始 1-完成 2-未完成", example = "1")
    private Integer status;
}