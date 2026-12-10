package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 课时视图对象（含学习进度）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "课时信息")
public class LessonVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "课时ID", example = "1")
    private Long id;

    @Schema(description = "单元ID", example = "1")
    private Long unitId;

    @Schema(description = "课时序号", example = "1")
    private String lessonNo;

    @Schema(description = "课时名称", example = "小蝌蚪找妈妈")
    private String title;

    @Schema(description = "类型：阅读/识字/口语交际/语文园地/计算/图形/综合", example = "阅读")
    private String lessonType;

    @Schema(description = "页码区间", example = "2-4")
    private String pageRange;

    @Schema(description = "重点字词 / 公式概念")
    private String keyWords;

    @Schema(description = "学习要点")
    private String keyPoints;

    @Schema(description = "课文原文 / 知识讲解")
    private String content;

    @Schema(description = "生字表（带拼音）/ 核心概念")
    private String newWords;

    @Schema(description = "词语积累 / 公式口诀")
    private String wordsList;

    @Schema(description = "课后练习 / 例题")
    private String exercises;

    @Schema(description = "学习目标")
    private String learningGoals;

    @Schema(description = "难度：1-易 2-中 3-难", example = "2")
    private Integer difficulty;

    @Schema(description = "学习状态：0-未学 1-在学 2-已学 3-已掌握", example = "1")
    private Integer status;

    @Schema(description = "掌握度：A/B/C", example = "B")
    private String mastery;

    @Schema(description = "累计学习分钟", example = "25")
    private Integer studyMinutes;

    @Schema(description = "最近学习日期", example = "2026-12-03")
    private LocalDate lastStudyDate;

    @Schema(description = "备注")
    private String note;
}