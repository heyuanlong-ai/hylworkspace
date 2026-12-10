package com.example.diary.controller;

import com.example.diary.common.PageResult;
import com.example.diary.common.Result;
import com.example.diary.dto.request.ExamMaterialStatusRequest;
import com.example.diary.dto.request.ExamMockUpdateRequest;
import com.example.diary.dto.request.ExamPlanCheckRequest;
import com.example.diary.dto.request.ExamPlanQueryRequest;
import com.example.diary.dto.request.ExamRecallUpdateRequest;
import com.example.diary.dto.response.ExamMaterialVO;
import com.example.diary.dto.response.ExamMockVO;
import com.example.diary.dto.response.ExamOverviewVO;
import com.example.diary.dto.response.ExamPlanVO;
import com.example.diary.dto.response.ExamRecallVO;
import com.example.diary.service.ExamService;
import com.example.diary.service.UserService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 教资备考控制器
 * 对应 Excel《小学教资数学备考打卡表_2027》的四个子表
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/exam")
@RequiredArgsConstructor
@Tag(name = "教资备考", description = "102 天备考打卡、背诵追踪、模考记录与资料清单")
public class ExamController {

    private final ExamService examService;

    private final UserService userService;

    /**
     * 查询进度看板
     *
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 进度看板数据
     */
    @GetMapping("/overview")
    @Operation(summary = "进度看板", description = "统计计划天数、完成率、各科完成数、模考与背诵进度")
    public Result<ExamOverviewVO> getOverview(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.getOverview(userId));
    }

    /**
     * 查询某天的备考计划
     *
     * @param date       日期，为空取今天
     * @param viewUserId 查看目标用户ID
     * @return 计划详情
     */
    @GetMapping("/plan/day")
    @Operation(summary = "当日计划", description = "查询指定日期的备考计划，用于今日打卡与补打卡")
    public Result<ExamPlanVO> getDayPlan(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.getDayPlan(userId, date));
    }

    /**
     * 查询某天的全部备考计划（一天多科目）
     *
     * @param date       日期，为空取今天
     * @param viewUserId 查看目标用户ID
     * @return 计划列表
     */
    @GetMapping("/plan/day/list")
    @Operation(summary = "当日全部计划", description = "返回指定日期的所有备考计划，避免一天多科目时数据丢失")
    public Result<List<ExamPlanVO>> listDayPlans(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.listDayPlans(userId, date));
    }

    /**
     * 分页查询全周期备考计划
     *
     * @param request    查询请求
     * @param viewUserId 查看目标用户ID
     * @return 分页结果
     */
    @GetMapping("/plan/page")
    @Operation(summary = "全周期计划", description = "按阶段、科目、状态筛选 102 天备考计划")
    public Result<PageResult<ExamPlanVO>> pagePlan(ExamPlanQueryRequest request,
                                                   @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.pagePlan(userId, request));
    }

    /**
     * 打卡
     *
     * @param id      计划ID
     * @param request 打卡请求
     * @return 打卡后的计划信息
     */
    @PutMapping("/plan/{id}/check")
    @Operation(summary = "打卡", description = "标记完成为 √、未完成为 ×，或取消打卡")
    public Result<ExamPlanVO> checkPlan(@PathVariable Long id,
                                        @Valid @RequestBody ExamPlanCheckRequest request) {
        Long userId = UserContext.getUserId();
        return Result.success(examService.checkPlan(userId, id, request));
    }

    /**
     * 查询背诵追踪列表
     *
     * @param onlyDue    是否只看今日应复习
     * @param viewUserId 查看目标用户ID
     * @return 背诵列表
     */
    @GetMapping("/recall/list")
    @Operation(summary = "背诵追踪列表", description = "按 1-2-4-7 天滚动复盘规则返回，可只看今日应复习")
    public Result<List<ExamRecallVO>> listRecall(@RequestParam(required = false) Boolean onlyDue,
                                                 @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.listRecall(userId, onlyDue));
    }

    /**
     * 更新背诵进度
     *
     * @param id      背诵ID
     * @param request 更新请求
     * @return 更新后的背诵信息
     */
    @PutMapping("/recall/{id}")
    @Operation(summary = "更新背诵进度", description = "填写首背日期、第2/4/7天复习日期与掌握度 A/B/C")
    public Result<ExamRecallVO> updateRecall(@PathVariable Long id,
                                             @Valid @RequestBody ExamRecallUpdateRequest request) {
        Long userId = UserContext.getUserId();
        return Result.success(examService.updateRecall(userId, id, request));
    }

    /**
     * 查询模考记录列表
     *
     * @param viewUserId 查看目标用户ID
     * @return 模考记录列表
     */
    @GetMapping("/mock/list")
    @Operation(summary = "模考记录列表", description = "查询真题与模考的得分记录")
    public Result<List<ExamMockVO>> listMock(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.listMock(userId));
    }

    /**
     * 更新模考记录
     *
     * @param id      模考ID
     * @param request 更新请求
     * @return 更新后的模考信息
     */
    @PutMapping("/mock/{id}")
    @Operation(summary = "更新模考记录", description = "填写考试日期、科一/科二得分、是否手写、问题与下一步")
    public Result<ExamMockVO> updateMock(@PathVariable Long id,
                                         @Valid @RequestBody ExamMockUpdateRequest request) {
        Long userId = UserContext.getUserId();
        return Result.success(examService.updateMock(userId, id, request));
    }

    /**
     * 查询备考资料清单
     *
     * @param category   类别，为空查全部
     * @param viewUserId 查看目标用户ID
     * @return 资料列表
     */
    @GetMapping("/material/list")
    @Operation(summary = "资料清单", description = "按 免费/必买/可选/不买 四档查询备考资料")
    public Result<List<ExamMaterialVO>> listMaterial(@RequestParam(required = false) String category,
                                                     @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(examService.listMaterial(userId, category));
    }

    /**
     * 更新资料状态
     *
     * @param id      资料ID
     * @param request 状态请求
     * @return 更新后的资料信息
     */
    @PutMapping("/material/{id}/status")
    @Operation(summary = "更新资料状态", description = "切换待办 / 已办")
    public Result<ExamMaterialVO> updateMaterialStatus(@PathVariable Long id,
                                                       @Valid @RequestBody ExamMaterialStatusRequest request) {
        Long userId = UserContext.getUserId();
        return Result.success(examService.updateMaterialStatus(userId, id, request.getStatus()));
    }
}