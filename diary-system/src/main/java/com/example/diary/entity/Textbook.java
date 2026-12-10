package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教材实体类：一本教材一行
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_textbook")
public class Textbook implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学科编码：chinese/math
     */
    private String subjectCode;

    /**
     * 关联学科字典ID
     */
    private Long subjectId;

    /**
     * 年级，如 二年级
     */
    private String grade;

    /**
     * 学期：上册/下册
     */
    private String semester;

    /**
     * 版本：统编版/苏教版
     */
    private String publisher;

    /**
     * 教材年份版本
     */
    private String edition;

    /**
     * 教材名称
     */
    private String title;

    /**
     * 封面地址
     */
    private String cover;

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