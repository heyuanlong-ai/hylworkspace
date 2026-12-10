package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 学习任务分页查询请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "学习任务分页查询请求")
public class TaskQueryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private Long current;

    /**
     * 每页条数
     */
    @Schema(description = "每页条数", example = "10")
    private Long size;

    /**
     * 状态：0-待办 1-已完成，为空查全部
     */
    @Schema(description = "状态：0-待办 1-已完成，为空查全部", example = "0")
    private Integer status;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    /**
     * 截止日期（yyyy-MM-dd），为空查全部
     */
    @Schema(description = "截止日期", example = "2026-12-02")
    private String dueDate;

    /**
     * 关键词（标题模糊匹配）
     */
    @Schema(description = "关键词", example = "练习册")
    private String keyword;
}