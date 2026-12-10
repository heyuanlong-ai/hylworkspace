package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 教材视图对象（含学习进度汇总）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教材信息")
public class TextbookVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教材ID", example = "1")
    private Long id;

    @Schema(description = "学科编码：chinese/math", example = "chinese")
    private String subjectCode;

    @Schema(description = "学科名称", example = "语文")
    private String subjectName;

    @Schema(description = "学科主题色", example = "#ff7a45")
    private String subjectColor;

    @Schema(description = "学科图标", example = "📖")
    private String subjectIcon;

    @Schema(description = "年级", example = "二年级")
    private String grade;

    @Schema(description = "学期：上册/下册", example = "上册")
    private String semester;

    @Schema(description = "版本", example = "统编版")
    private String publisher;

    @Schema(description = "教材名称", example = "语文 二年级上册（统编版）")
    private String title;

    @Schema(description = "课时总数", example = "25")
    private Integer lessonTotal;

    @Schema(description = "已完成课时数（已学 + 已掌握）", example = "6")
    private Integer lessonDone;

    @Schema(description = "完成率（百分比，0-100）", example = "24.0")
    private Double rate;
}