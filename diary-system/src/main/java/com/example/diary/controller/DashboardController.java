package com.example.diary.controller;

import com.example.diary.common.Result;
import com.example.diary.dto.response.FamilyDashboardVO;
import com.example.diary.service.DashboardService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家庭学习看板控制器
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "家庭看板", description = "聚合孩子学习进度、今日任务、口算统计与教资备考进展")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 查询家庭学习看板
     *
     * @param viewUserId 查看目标学生ID，家长可传孩子ID
     * @return 看板聚合数据
     */
    @GetMapping("/family")
    @Operation(summary = "家庭学习看板", description = "一次性返回看板所需的全部聚合数据")
    public Result<FamilyDashboardVO> getFamilyDashboard(@RequestParam(required = false) Long viewUserId) {
        Long operatorId = UserContext.getUserId();
        return Result.success(dashboardService.getFamilyDashboard(operatorId, viewUserId));
    }
}