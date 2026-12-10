package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 教材单元视图对象（含课时列表）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教材单元信息")
public class UnitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "单元ID", example = "1")
    private Long id;

    @Schema(description = "教材ID", example = "1")
    private Long textbookId;

    @Schema(description = "单元序号", example = "1")
    private Integer unitNo;

    @Schema(description = "单元名称", example = "第一单元")
    private String title;

    @Schema(description = "单元主题", example = "大自然的秘密")
    private String theme;

    @Schema(description = "单元目标")
    private String objectives;

    @Schema(description = "课时总数", example = "6")
    private Integer lessonTotal;

    @Schema(description = "已完成课时数", example = "2")
    private Integer lessonDone;

    @Schema(description = "课时列表")
    private List<LessonVO> lessons;
}