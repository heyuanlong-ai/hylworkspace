package com.example.diary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 口算练习记录实体类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@TableName("biz_oral_calc_record")
public class OralCalcRecord implements Serializable {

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
     * 总题数
     */
    private Integer total;

    /**
     * 正确题数
     */
    private Integer correct;

    /**
     * 用时（秒）
     */
    private Integer durationSeconds;

    /**
     * 错题，多个用英文逗号分隔
     */
    private String wrongList;

    /**
     * 练习日期
     */
    private LocalDate practiceDate;

    /**
     * 操作人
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