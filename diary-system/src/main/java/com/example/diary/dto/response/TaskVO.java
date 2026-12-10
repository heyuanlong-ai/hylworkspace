package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学习任务视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "学习任务信息")
public class TaskVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    @Schema(description = "任务ID", example = "1")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "2")
    private Long userId;

    /**
     * 学科ID
     */
    @Schema(description = "学科ID", example = "2")
    private Long subjectId;

    /**
     * 学科名称
     */
    @Schema(description = "学科名称", example = "数学")
    private String subjectName;

    /**
     * 学科主题色
     */
    @Schema(description = "学科主题色", example = "#4f8cff")
    private String subjectColor;

    /**
     * 学科图标
     */
    @Schema(description = "学科图标", example = "🔢")
    private String subjectIcon;

    /**
     * 任务标题
     */
    @Schema(description = "任务标题", example = "数学练习册 P12")
    private String title;

    /**
     * 任务说明
     */
    @Schema(description = "任务说明", example = "两位数加法，共 20 题")
    private String detail;

    /**
     * 截止日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "截止日期", example = "2026-12-02")
    private LocalDate dueDate;

    /**
     * 状态：0-待办 1-已完成
     */
    @Schema(description = "状态：0-待办 1-已完成", example = "0")
    private Integer status;

    /**
     * 优先级：1-高 2-中 3-低
     */
    @Schema(description = "优先级：1-高 2-中 3-低", example = "2")
    private Integer priority;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "完成时间", example = "2026-12-02 20:15:00")
    private LocalDateTime finishTime;

    /**
     * 关联教材ID
     */
    @Schema(description = "关联教材ID", example = "3")
    private Long textbookId;

    /**
     * 关联课时ID
     */
    @Schema(description = "关联课时ID", example = "10")
    private Long lessonId;

    /**
     * 关联课时名称（便于前端展示）
     */
    @Schema(description = "关联课时名称", example = "2~6的乘法口诀")
    private String lessonTitle;

    /**
     * 完成可获得星星数
     */
    @Schema(description = "完成可获得星星数", example = "1")
    private Integer rewardStar;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2026-12-02 08:00:00")
    private LocalDateTime createTime;
}