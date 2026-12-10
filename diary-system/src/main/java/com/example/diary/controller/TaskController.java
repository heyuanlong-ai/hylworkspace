package com.example.diary.controller;

import com.example.diary.common.PageResult;
import com.example.diary.common.Result;
import com.example.diary.dto.request.TaskAddRequest;
import com.example.diary.dto.request.TaskAssignRequest;
import com.example.diary.dto.request.TaskQueryRequest;
import com.example.diary.dto.request.TaskUpdateRequest;
import com.example.diary.dto.response.TaskVO;
import com.example.diary.service.TaskService;
import com.example.diary.service.UserService;
import com.example.diary.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学习任务控制器
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
@Tag(name = "学习任务", description = "作业清单的增删改查与完成勾选")
public class TaskController {

    private final TaskService taskService;

    private final UserService userService;

    /**
     * 新增任务
     *
     * @param request 新增请求
     * @return 任务ID
     */
    @PostMapping
    @Operation(summary = "新增任务", description = "新增一条学习任务")
    public Result<Long> addTask(@Valid @RequestBody TaskAddRequest request) {
        Long userId = UserContext.getUserId();
        return Result.success("新增成功", taskService.addTask(userId, request));
    }

    /**
     * 布置任务（家长可为孩子布置）
     *
     * @param request 布置请求
     * @return 任务ID
     */
    @PostMapping("/assign")
    @Operation(summary = "布置任务", description = "家长可为孩子布置学习任务，学生也可为自己布置")
    public Result<Long> assignTask(@Valid @RequestBody TaskAssignRequest request) {
        Long operatorId = UserContext.getUserId();
        return Result.success("布置成功", taskService.assignTask(operatorId, request));
    }

    /**
     * 更新任务
     *
     * @param request    更新请求
     * @param viewUserId 任务所属学生ID，家长代孩子操作时传孩子ID
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "更新任务", description = "更新学习任务内容")
    public Result<Void> updateTask(@Valid @RequestBody TaskUpdateRequest request,
                                   @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        taskService.updateTask(userId, request);
        return Result.success();
    }

    /**
     * 删除任务
     *
     * @param id         任务ID
     * @param viewUserId 任务所属学生ID，家长代孩子操作时传孩子ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务", description = "删除指定学习任务")
    public Result<Void> deleteTask(@PathVariable Long id,
                                   @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        taskService.deleteTask(userId, id);
        return Result.success();
    }

    /**
     * 勾选 / 取消勾选任务
     *
     * @param id         任务ID
     * @param viewUserId 任务所属学生ID，家长代孩子勾选时传孩子ID
     * @return 切换后的任务信息
     */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "切换任务状态", description = "勾选或取消勾选任务完成状态，家长可代孩子操作")
    public Result<TaskVO> toggleTask(@PathVariable Long id,
                                     @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(taskService.toggleTask(userId, id));
    }

    /**
     * 查询任务详情
     *
     * @param id         任务ID
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 任务详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "任务详情", description = "根据ID查询任务详情，家长可指定查看孩子数据")
    public Result<TaskVO> getTaskDetail(@PathVariable Long id,
                                        @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(taskService.getTaskDetail(userId, id));
    }

    /**
     * 分页查询任务
     *
     * @param request    查询请求
     * @param viewUserId 查看目标用户ID，家长可传孩子ID
     * @return 分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询任务", description = "按状态、学科、日期分页查询任务")
    public Result<PageResult<TaskVO>> pageTask(TaskQueryRequest request,
                                               @RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(taskService.pageTask(userId, request));
    }

    /**
     * 查询今日任务清单
     *
     * @param viewUserId 查看目标用户ID
     * @return 今日任务列表
     */
    @GetMapping("/today")
    @Operation(summary = "今日任务清单", description = "查询截止日期为今天的任务")
    public Result<List<TaskVO>> listToday(@RequestParam(required = false) Long viewUserId) {
        Long userId = userService.resolveViewUserId(UserContext.getUserId(), viewUserId);
        return Result.success(taskService.listToday(userId));
    }
}