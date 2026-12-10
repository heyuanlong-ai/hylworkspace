package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教资背诵追踪实体类（对应 Excel 04_背诵追踪）
 * 按第 1-2-4-7 天滚动复盘
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_exam_recall")
public class ExamRecall implements Serializable {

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
     * 序号
     */
    private Integer seq;

    /**
     * 模块，如 教育基础
     */
    private String module;

    /**
     * 背诵要点
     */
    private String content;

    /**
     * 建议首背周
     */
    private String suggestWeek;

    /**
     * 首背日期
     */
    private LocalDate firstDate;

    /**
     * 第2天复盘日期
     */
    private LocalDate review2Date;

    /**
     * 第4天复盘日期
     */
    private LocalDate review4Date;

    /**
     * 第7天复盘日期
     */
    private LocalDate review7Date;

    /**
     * 掌握度：A/B/C
     */
    private String mastery;

    /**
     * 备注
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