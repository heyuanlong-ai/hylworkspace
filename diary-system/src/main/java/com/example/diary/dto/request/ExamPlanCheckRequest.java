package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 教资备考打卡请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资备考打卡请求")
public class ExamPlanCheckRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态：0-未开始 1-完成 2-未完成
     */
    @NotNull(message = "打卡状态不能为空")
    @Min(value = 0, message = "打卡状态只能是 0/1/2")
    @Max(value = 2, message = "打卡状态只能是 0/1/2")
    @Schema(description = "状态：0-未开始 1-完成 2-未完成", example = "1")
    private Integer done;

    /**
     * 实际时长（小时），可为空
     */
    @DecimalMin(value = "0.0", message = "实际时长不能为负数")
    @DecimalMax(value = "24.0", message = "实际时长不能超过24小时")
    @Schema(description = "实际时长（小时）", example = "1.5")
    private BigDecimal actualHours;

    /**
     * 复盘笔记 / 卡点
     */
    @Size(max = 500, message = "复盘笔记最多500字")
    @Schema(description = "复盘笔记 / 卡点", example = "教育观三条已背熟，材料题模板还需再练")
    private String note;
}