package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 日记分页查询请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "日记分页查询请求")
public class DiaryPageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private Long current = 1L;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Long size = 10L;

    /**
     * 搜索关键词（标题或内容模糊匹配）
     */
    @Schema(description = "搜索关键词", example = "心情")
    private String keyword;

    /**
     * 心情标签
     */
    @Schema(description = "心情标签", example = "1")
    private Integer mood;

    /**
     * 标签筛选（模糊匹配）
     */
    @Schema(description = "标签筛选，模糊匹配", example = "开发")
    private String tags;

    /**
     * 开始日期
     */
    @Schema(description = "开始日期 yyyy-MM-dd", example = "2024-01-01")
    private String startDate;

    /**
     * 结束日期
     */
    @Schema(description = "结束日期 yyyy-MM-dd", example = "2024-12-31")
    private String endDate;

    /**
     * 学科ID筛选
     */
    @Schema(description = "学科ID筛选", example = "2")
    private Long subjectId;
}