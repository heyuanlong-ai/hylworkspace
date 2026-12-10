package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 口算练习统计视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "口算练习统计")
public class OralCalcStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "累计练习题数", example = "120")
    private Integer total;

    @Schema(description = "累计正确题数", example = "110")
    private Integer correct;

    @Schema(description = "正确率（百分比，0-100）", example = "91.67")
    private Double accuracy;

    @Schema(description = "今日练习题数", example = "20")
    private Integer todayTotal;

    @Schema(description = "今日正确题数", example = "18")
    private Integer todayCorrect;

    @Schema(description = "最近一次练习记录")
    private List<OralCalcRecordVO> recentRecords;
}