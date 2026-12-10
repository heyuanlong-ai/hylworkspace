package com.example.diary.service;

import com.example.diary.common.PageResult;
import com.example.diary.dto.request.TaskAddRequest;
import com.example.diary.dto.request.TaskAssignRequest;
import com.example.diary.dto.request.TaskQueryRequest;
import com.example.diary.dto.request.TaskUpdateRequest;
import com.example.diary.dto.response.TaskVO;

import java.util.List;

/**
 * 学习任务服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface TaskService {

    /**
     * 新增学习任务
     *
     * @param userId  用户ID
     * @param request 新增请求
     * @return 任务ID
     */
    Long addTask(Long userId, TaskAddRequest request);

    /**
     * 布置学习任务（家长可为孩子布置，学生也可为自己布置）
     *
     * @param operatorId 实际操作人ID（当前登录用户）
     * @param request    布置请求
     * @return 任务ID
     */
    Long assignTask(Long operatorId, TaskAssignRequest request);

    /**
     * 更新学习任务
     *
     * @param userId  用户ID
     * @param request 更新请求
     */
    void updateTask(Long userId, TaskUpdateRequest request);

    /**
     * 删除学习任务
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     */
    void deleteTask(Long userId, Long taskId);

    /**
     * 切换任务完成状态
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 切换后的任务信息
     */
    TaskVO toggleTask(Long userId, Long taskId);

    /**
     * 根据ID查询任务详情
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 任务详情
     */
    TaskVO getTaskDetail(Long userId, Long taskId);

    /**
     * 分页查询学习任务
     *
     * @param userId  用户ID
     * @param request 查询请求
     * @return 分页结果
     */
    PageResult<TaskVO> pageTask(Long userId, TaskQueryRequest request);

    /**
     * 查询今日任务清单
     *
     * @param userId 用户ID
     * @return 任务列表（待办在前，按优先级排序）
     */
    List<TaskVO> listToday(Long userId);
}