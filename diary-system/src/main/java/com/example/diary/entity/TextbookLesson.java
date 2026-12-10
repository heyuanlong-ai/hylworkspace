package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教材课时实体类：课文 / 识字 / 口语交际 / 语文园地 / 数学课时
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_textbook_lesson")
public class TextbookLesson implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单元ID
     */
    private Long unitId;

    /**
     * 课时序号，如 1 / 识字1
     */
    private String lessonNo;

    /**
     * 课时名称
     */
    private String title;

    /**
     * 类型：阅读/识字/口语交际/语文园地/计算/图形/综合
     */
    private String lessonType;

    /**
     * 页码区间
     */
    private String pageRange;

    /**
     * 重点字词 / 公式概念
     */
    private String keyWords;

    /**
     * 学习要点
     */
    private String keyPoints;

    /**
     * 课文原文 / 知识讲解
     */
    private String content;

    /**
     * 生字表（带拼音）/ 核心概念
     */
    private String newWords;

    /**
     * 词语积累 / 公式口诀
     */
    private String wordsList;

    /**
     * 课后练习 / 例题
     */
    private String exercises;

    /**
     * 学习目标
     */
    private String learningGoals;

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