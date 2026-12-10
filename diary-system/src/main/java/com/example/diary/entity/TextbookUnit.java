package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教材单元实体类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_textbook_unit")
public class TextbookUnit implements Serializable {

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
     * 单元序号
     */
    private Integer unitNo;

    /**
     * 单元名称
     */
    private String title;

    /**
     * 单元主题
     */
    private String theme;

    /**
     * 单元目标
     */
    private String objectives;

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