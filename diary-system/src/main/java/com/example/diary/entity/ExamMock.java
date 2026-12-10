package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教资模考记录实体类（对应 Excel 05_模考记录）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_exam_mock")
public class ExamMock implements Serializable {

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
     * 类型：真题 / 模考
     */
    private String mockType;

    /**
     * 卷别 / 内容
     */
    private String paper;

    /**
     * 考试日期
     */
    private LocalDate examDate;

    /**
     * 科一得分
     */
    private BigDecimal score1;

    /**
     * 科二得分
     */
    private BigDecimal score2;

    /**
     * 大题是否手写：0-否 1-是
     */
    private Integer handwritten;

    /**
     * 主要问题（丢分点）
     */
    private String problem;

    /**
     * 下一步动作
     */
    private String nextAction;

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