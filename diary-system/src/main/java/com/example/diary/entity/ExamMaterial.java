package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教资备考资料清单实体类（对应 Excel 06_资料清单）
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_exam_material")
public class ExamMaterial implements Serializable {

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
     * 类别：免费 / 必买 / 可选 / 不买
     */
    private String category;

    /**
     * 资料名称
     */
    private String name;

    /**
     * 用途
     */
    private String purpose;

    /**
     * 获取渠道（网址 / 搜索词）
     */
    private String channel;

    /**
     * 参考价下限（元）
     */
    private BigDecimal priceMin;

    /**
     * 参考价上限（元）
     */
    private BigDecimal priceMax;

    /**
     * 状态：待办 / 已办
     */
    private String status;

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