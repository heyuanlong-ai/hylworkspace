package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 家庭学习看板聚合视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "家庭学习看板")
public class FamilyDashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "当前查看的学生信息")
    private UserInfoVO viewUser;

    @Schema(description = "家长名下的孩子列表（用于看板切换）")
    private List<UserInfoVO> children;

    @Schema(description = "今日任务总数", example = "5")
    private Integer taskTotal;

    @Schema(description = "今日已完成任务数", example = "3")
    private Integer taskDone;

    @Schema(description = "今日任务完成率（百分比，0-100）", example = "60.0")
    private Double taskRate;

    @Schema(description = "累计获得星星数", example = "28")
    private Long starCount;

    @Schema(description = "今日任务清单")
    private List<TaskVO> todayTasks;

    @Schema(description = "教材学习进度（语文 / 数学）")
    private List<TextbookVO> textbooks;

    @Schema(description = "口算练习统计")
    private OralCalcStatsVO oralCalc;

    @Schema(description = "家长本人的教资备考进度")
    private ExamOverviewVO exam;

    @Schema(description = "今日学习建议（自动生成，如“今天先完成语文第3课朗读”）")
    private String suggestion;
}