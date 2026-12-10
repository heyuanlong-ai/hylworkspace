package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学习任务实体类（作业清单）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_task")
public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（学生）
     */
    private Long userId;

    /**
     * 学科ID
     */
    private Long subjectId;

    /**
     * 关联教材ID（可选，家长按教材布置任务时使用）
     */
    private Long textbookId;

    /**
     * 关联课时ID（可选）
     */
    private Long lessonId;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 任务说明
     */
    private String detail;

    /**
     * 截止日期（通常为当天）
     */
    private LocalDate dueDate;

    /**
     * 状态：0-待办 1-已完成
     */
    private Integer status;

    /**
     * 优先级：1-高 2-中 3-低
     */
    private Integer priority;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 完成可获得星星数
     */
    private Integer rewardStar;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标识：0-未删除 1-已删除
     */
    @TableLogic
    private Integer deleted;
}