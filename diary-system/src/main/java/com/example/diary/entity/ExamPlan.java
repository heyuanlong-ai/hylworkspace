package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教资备考计划实体类（对应 Excel 02_每日打卡）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_exam_plan")
public class ExamPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（备考人）
     */
    private Long userId;

    /**
     * 序号（第几天，从1开始）
     */
    private Integer seq;

    /**
     * 计划日期
     */
    private LocalDate planDate;

    /**
     * 星期
     */
    private String weekday;

    /**
     * 阶段，如 阶段1 基础筑基
     */
    private String stage;

    /**
     * 科目：科一 / 科二 / 复盘·模考 / 笔试
     */
    private String subject;

    /**
     * 当日任务（按此执行）
     */
    private String content;

    /**
     * 计划时长（小时）
     */
    private BigDecimal planHours;

    /**
     * 状态：0-未开始 1-完成(√) 2-未完成(×)
     */
    private Integer done;

    /**
     * 实际时长（小时）
     */
    private BigDecimal actualHours;

    /**
     * 复盘笔记 / 卡点
     */
    private String note;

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