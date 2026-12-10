package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日记实体类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_diary")
public class Diary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 日记标题
     */
    private String title;

    /**
     * 日记内容
     */
    private String content;

    /**
     * 心情标签：1-开心 2-平静 3-难过 4-愤怒 5-其他
     */
    private Integer mood;

    /**
     * 天气
     */
    private String weather;

    /**
     * 今日完成的工作
     */
    private String workDone;

    /**
     * 明日计划
     */
    private String planNext;

    /**
     * 投入工时（小时）
     */
    private BigDecimal hours;

    /**
     * 标签，多个用英文逗号分隔
     */
    private String tags;

    /**
     * 是否置顶：0-否 1-是
     */
    private Integer isTop;

    /**
     * 学习日期（为空则按创建时间计算）
     */
    private LocalDate logDate;

    /**
     * 学科ID
     */
    private Long subjectId;

    /**
     * 学习时长（分钟）
     */
    private Integer studyMinutes;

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