package com.example.diary.controller;

import com.example.diary.common.Result;
import com.example.diary.dto.request.OralCalcSubmitRequest;
import com.example.diary.dto.request.StudyProgressUpdateRequest;
import com.example.diary.dto.response.CurriculumTreeVO;
import com.example.diary.dto.response.LessonVO;
import com.example.diary.dto.response.OralCalcRecordVO;
import com.example.diary.dto.response.OralCalcStatsVO;
import com.example.diary.dto.response.OralCalcVO;
import com.example.diary.dto.response.TextbookVO;
import com.example.diary.dto.response.WrongQuestionVO;
import com.example.diary.service.CurriculumService;
import com.example.diary.service.UserService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教材学习控制器
 * 支持家长通过 viewUserId 代孩子查看与更新学习进度
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/curriculum")
@RequiredArgsConstructor
@Tag(name = "教材学习", description = "语文（统编版）/ 数学（苏教版）教材目录、课时进度与口算练习")
public class CurriculumController {

    private final CurriculumService curriculumService;

    private final UserService userService;

    /**
     * 查询教材列表
     *
     * @param grade      年级，可选
     * @param semester   学期，可选
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 教材列表（含完成进度）
     */
    @GetMapping("/textbooks")
    @Operation(summary = "教材列表", description = "查询教材及其课时完成进度")
    public Result<List<TextbookVO>> listTextbooks(@RequestParam(required = false) String grade,
                                                  @RequestParam(required = false) String semester,
                                                  @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(curriculumService.listTextbooks(userId, grade, semester));
    }

    /**
     * 查询教材目录树
     *
     * @param textbookId 教材ID
     * @param viewUserId 查看目标用户ID
     * @return 教材 → 单元 → 课时 目录树（含进度）
     */
    @GetMapping("/tree")
    @Operation(summary = "教材目录树", description = "返回教材全部单元与课时，并带学习进度")
    public Result<CurriculumTreeVO> getTree(@RequestParam Long textbookId,
                                            @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(curriculumService.getTree(userId, textbookId));
    }

    /**
     * 查询单元课时列表
     *
     * @param unitId     单元ID
     * @param viewUserId 查看目标用户ID
     * @return 课时列表
     */
    @GetMapping("/lessons")
    @Operation(summary = "单元课时列表", description = "查询指定单元下的全部课时及进度")
    public Result<List<LessonVO>> listLessons(@RequestParam Long unitId,
                                              @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(curriculumService.listLessons(userId, unitId));
    }

    /**
     * 更新课时学习进度
     *
     * @param request    更新请求
     * @param viewUserId 学生用户ID，家长代孩子操作时传孩子ID
     * @return 更新后的课时信息
     */
    @PutMapping("/progress")
    @Operation(summary = "更新课时进度", description = "家长可代孩子标记课时状态、掌握度与学习时长")
    public Result<LessonVO> updateProgress(@Valid @RequestBody StudyProgressUpdateRequest request,
                                           @RequestParam(required = false) Long viewUserId) {
        Long studentId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success("进度已更新",
                curriculumService.updateProgress(studentId, UserContext.getUserId(), request));
    }

    /**
     * 查询口算题目
     *
     * @param textbookId 教材ID
     * @param unitId     单元ID，可选
     * @param limit      取题数量，默认 10
     * @return 口算题目列表
     */
    @GetMapping("/oral-calc")
    @Operation(summary = "口算取题", description = "按教材或单元随机抽取口算题，用于每日练习")
    public Result<List<OralCalcVO>> listOralCalc(@RequestParam Long textbookId,
                                                 @RequestParam(required = false) Long unitId,
                                                 @RequestParam(required = false) Integer limit) {
        return Result.success(curriculumService.listOralCalc(textbookId, unitId, limit));
    }

    /**
     * 提交口算练习结果
     *
     * @param request    提交请求
     * @param viewUserId 学生用户ID
     * @return 本次练习记录
     */
    @PostMapping("/oral-calc/submit")
    @Operation(summary = "提交口算结果", description = "记录一次口算练习的正确题数与错题")
    public Result<OralCalcRecordVO> submitOralCalc(@Valid @RequestBody OralCalcSubmitRequest request,
                                                   @RequestParam(required = false) Long viewUserId) {
        Long studentId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success("已记录本次练习",
                curriculumService.submitOralCalc(studentId, UserContext.getUserId(), request));
    }

    /**
     * 查询口算练习统计
     *
     * @param viewUserId 查看目标用户ID
     * @return 口算统计
     */
    @GetMapping("/oral-calc/stats")
    @Operation(summary = "口算练习统计", description = "统计累计正确率与今日练习情况")
    public Result<OralCalcStatsVO> getOralCalcStats(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(curriculumService.getOralCalcStats(userId));
    }

    /**
     * 查询口算错题本
     *
     * @param viewUserId 查看目标用户ID
     * @param limit      返回条数，默认 20
     * @return 按答错次数倒序排列的错题列表
     */
    @GetMapping("/oral-calc/wrong")
    @Operation(summary = "口算错题本", description = "汇总历史练习中的错题，按答错次数倒序返回，便于针对性重练")
    public Result<List<WrongQuestionVO>> listWrongQuestions(@RequestParam(required = false) Long viewUserId,
                                                            @RequestParam(required = false) Integer limit) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(curriculumService.listWrongQuestions(userId, limit));
    }
}