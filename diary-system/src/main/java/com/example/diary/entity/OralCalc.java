package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 口算题库实体类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_oral_calc")
public class OralCalc implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 算式，如 2×3
     */
    private String expression;

    /**
     * 答案，如 6 / 3…1
     */
    private String answer;

    /**
     * 难度：1-易 2-中 3-难
     */
    private Integer difficulty;

    /**
     * 排序号
     */
    private Integer sort;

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