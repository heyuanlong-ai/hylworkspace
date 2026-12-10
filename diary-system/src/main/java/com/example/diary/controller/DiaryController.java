package com.example.diary.controller;

import com.example.diary.common.PageResult;
import com.example.diary.common.Result;
import com.example.diary.dto.request.DiaryAddRequest;
import com.example.diary.dto.request.DiaryPageRequest;
import com.example.diary.dto.request.DiaryUpdateRequest;
import com.example.diary.dto.response.DiaryStatsVO;
import com.example.diary.dto.response.DiaryVO;
import com.example.diary.service.DiaryService;
import com.example.diary.service.UserService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 日记控制器
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
@Tag(name = "日记管理", description = "日记的增删改查接口")
public class DiaryController {

    private final DiaryService diaryService;

    private final UserService userService;

    /**
     * 新增日记
     *
     * @param request 新增日记请求
     * @return 日记ID
     */
    @PostMapping
    @Operation(summary = "新增日记", description = "创建一篇新的日记")
    public Result<Long> addDiary(@Valid @RequestBody DiaryAddRequest request) {
        Long userId = UserContext.getUserId();
        Long diaryId = diaryService.addDiary(userId, request);
        return Result.success("新增成功", diaryId);
    }

    /**
     * 更新日记
     *
     * @param request 更新日记请求
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新日记", description = "修改已有的日记内容")
    public Result<Void> updateDiary(@Valid @RequestBody DiaryUpdateRequest request) {
        Long userId = UserContext.getUserId();
        diaryService.updateDiary(userId, request);
        return Result.success("更新成功");
    }

    /**
     * 删除日记
     *
     * @param id 日记ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除日记", description = "根据ID删除指定日记")
    public Result<Void> deleteDiary(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        diaryService.deleteDiary(userId, id);
        return Result.success("删除成功");
    }

    /**
     * 获取日记详情
     *
     * @param id         日记ID
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 日记详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取日记详情", description = "根据ID获取日记详细内容，家长可指定查看孩子数据")
    public Result<DiaryVO> getDiaryDetail(@PathVariable Long id,
                                          @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        DiaryVO diary = diaryService.getDiaryDetail(userId, id);
        return Result.success(diary);
    }

    /**
     * 分页查询日记列表
     *
     * @param request    分页查询请求
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询日记列表", description = "分页获取日记列表，家长可指定查看孩子数据")
    public Result<PageResult<DiaryVO>> pageDiary(DiaryPageRequest request,
                                                 @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        PageResult<DiaryVO> pageResult = diaryService.pageDiary(userId, request);
        return Result.success(pageResult);
    }

    /**
     * 查询今天的日记
     *
     * @param viewUserId 查看目标用户ID
     * @return 今日日记列表
     */
    @GetMapping("/today")
    @Operation(summary = "查询今日日记", description = "获取今天创建的所有日记，置顶优先")
    public Result<List<DiaryVO>> getTodayDiaries(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        List<DiaryVO> diaries = diaryService.getTodayDiaries(userId);
        return Result.success(diaries);
    }

    /**
     * 查询日记统计
     *
     * @param viewUserId 查看目标用户ID
     * @return 统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "查询日记统计", description = "统计日记总数、学习时长、任务完成、星星与学科分布")
    public Result<DiaryStatsVO> getDiaryStats(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        DiaryStatsVO stats = diaryService.getDiaryStats(userId);
        return Result.success(stats);
    }
}