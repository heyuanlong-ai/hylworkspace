package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生学习进度实体类：学生 × 课时
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_study_progress")
public class StudyProgress implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学生用户ID
     */
    private Long userId;

    /**
     * 教材ID
     */
    private Long textbookId;

    /**
     * 单元ID
     */
    private Long unitId;

    /**
     * 课时ID
     */
    private Long lessonId;

    /**
     * 状态：0-未学 1-在学 2-已学 3-已掌握
     */
    private Integer status;

    /**
     * 掌握度：A/B/C
     */
    private String mastery;

    /**
     * 累计学习分钟
     */
    private Integer studyMinutes;

    /**
     * 最近学习日期
     */
    private LocalDate lastStudyDate;

    /**
     * 备注
     */
    private String note;

    /**
     * 最后操作人（家长代操作时记录）
     */
    private Long operatorId;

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
}