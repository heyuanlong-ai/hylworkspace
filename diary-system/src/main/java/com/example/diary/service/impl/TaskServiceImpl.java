package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.common.ResultCode;
import com.example.diary.dto.request.TaskAddRequest;
import com.example.diary.dto.request.TaskAssignRequest;
import com.example.diary.dto.request.TaskQueryRequest;
import com.example.diary.dto.request.TaskUpdateRequest;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.dto.response.TaskVO;
import com.example.diary.entity.Task;
import com.example.diary.entity.TextbookLesson;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.TaskMapper;
import com.example.diary.mapper.TextbookLessonMapper;
import com.example.diary.service.SubjectService;
import com.example.diary.service.TaskService;
import com.example.diary.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习任务服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    /**
     * 日期格式化器
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 任务状态：待办
     */
    private static final int STATUS_TODO = 0;

    /**
     * 任务状态：已完成
     */
    private static final int STATUS_DONE = 1;

    private final TaskMapper taskMapper;

    private final SubjectService subjectService;

    private final UserService userService;

    private final TextbookLessonMapper textbookLessonMapper;

    @Override
    public Long addTask(Long userId, TaskAddRequest request) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        Task task = new Task();
        task.setUserId(userId);
        task.setSubjectId(request.getSubjectId());
        task.setTitle(request.getTitle());
        task.setDetail(request.getDetail());
        task.setDueDate(request.getDueDate() != null ? request.getDueDate() : LocalDate.now());
        task.setStatus(STATUS_TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : 2);
        task.setRewardStar(request.getRewardStar() != null ? request.getRewardStar() : 1);

        int result = taskMapper.insert(task);
        if (result <= 0) {
            log.error("新增任务失败，用户ID：{}", userId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "新增任务失败，请稍后重试");
        }

        log.info("新增任务成功，用户ID：{}，任务ID：{}", userId, task.getId());
        return task.getId();
    }

    @Override
    public Long assignTask(Long operatorId, TaskAssignRequest request) {
        if (operatorId == null || operatorId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null || StrUtil.isBlank(request.getTitle())) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "任务标题不能为空");
        }

        // 家长可指定孩子，学生只能为自己布置；越权时由 resolveViewUserId 抛出异常
        Long targetUserId = userService.resolveViewUserId(operatorId, request.getTargetUserId());

        Task task = new Task();
        task.setUserId(targetUserId);
        task.setSubjectId(request.getSubjectId());
        task.setTextbookId(request.getTextbookId());
        task.setLessonId(request.getLessonId());
        task.setTitle(request.getTitle().trim());
        task.setDetail(request.getDetail());
        task.setDueDate(request.getDueDate() != null ? request.getDueDate() : LocalDate.now());
        task.setStatus(STATUS_TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : 2);
        task.setRewardStar(request.getRewardStar() != null ? request.getRewardStar() : 1);

        int result = taskMapper.insert(task);
        if (result <= 0) {
            log.error("布置任务失败，操作人ID：{}，目标用户ID：{}", operatorId, targetUserId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "布置任务失败，请稍后重试");
        }

        log.info("布置任务成功，操作人ID：{}，学生ID：{}，任务ID：{}", operatorId, targetUserId, task.getId());
        return task.getId();
    }

    @Override
    public void updateTask(Long userId, TaskUpdateRequest request) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null || request.getId() == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        Task task = getTaskAndCheckPermission(userId, request.getId());
        task.setSubjectId(request.getSubjectId());
        task.setTitle(request.getTitle());
        task.setDetail(request.getDetail());
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getRewardStar() != null) {
            task.setRewardStar(request.getRewardStar());
        }

        int result = taskMapper.updateById(task);
        if (result <= 0) {
            log.error("更新任务失败，任务ID：{}", request.getId());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新任务失败，请稍后重试");
        }

        log.info("更新任务成功，用户ID：{}，任务ID：{}", userId, request.getId());
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {
        if (userId == null || userId <= 0 || taskId == null || taskId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        getTaskAndCheckPermission(userId, taskId);

        int result = taskMapper.deleteById(taskId);
        if (result <= 0) {
            log.error("删除任务失败，任务ID：{}", taskId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "删除任务失败，请稍后重试");
        }

        log.info("删除任务成功，用户ID：{}，任务ID：{}", userId, taskId);
    }

    @Override
    public TaskVO toggleTask(Long userId, Long taskId) {
        if (userId == null || userId <= 0 || taskId == null || taskId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        Task task = getTaskAndCheckPermission(userId, taskId);
        if (task.getStatus() != null && task.getStatus() == STATUS_DONE) {
            task.setStatus(STATUS_TODO);
            task.setFinishTime(null);
        } else {
            task.setStatus(STATUS_DONE);
            task.setFinishTime(LocalDateTime.now());
        }

        int result = taskMapper.updateById(task);
        if (result <= 0) {
            log.error("切换任务状态失败，任务ID：{}", taskId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新任务状态失败，请稍后重试");
        }

        log.info("切换任务状态成功，任务ID：{}，新状态：{}", taskId, task.getStatus());
        return convertToVO(task, buildSubjectMap(), buildLessonTitleMap(Collections.singletonList(task)));
    }

    @Override
    public TaskVO getTaskDetail(Long userId, Long taskId) {
        if (userId == null || userId <= 0 || taskId == null || taskId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }
        Task task = getTaskAndCheckPermission(userId, taskId);
        return convertToVO(task, buildSubjectMap(), buildLessonTitleMap(Collections.singletonList(task)));
    }

    @Override
    public PageResult<TaskVO> pageTask(Long userId, TaskQueryRequest request) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        TaskQueryRequest finalRequest = request == null ? new TaskQueryRequest() : request;

        long current = finalRequest.getCurrent() != null && finalRequest.getCurrent() > 0 ? finalRequest.getCurrent() : 1L;
        long size = finalRequest.getSize() != null && finalRequest.getSize() > 0 ? finalRequest.getSize() : 20L;
        if (size > 100) {
            size = 100;
        }

        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getUserId, userId);

        if (finalRequest.getStatus() != null && finalRequest.getStatus() >= 0) {
            queryWrapper.eq(Task::getStatus, finalRequest.getStatus());
        }
        if (finalRequest.getSubjectId() != null && finalRequest.getSubjectId() > 0) {
            queryWrapper.eq(Task::getSubjectId, finalRequest.getSubjectId());
        }
        if (StrUtil.isNotBlank(finalRequest.getDueDate())) {
            try {
                LocalDate dueDate = LocalDate.parse(finalRequest.getDueDate(), DATE_FORMATTER);
                queryWrapper.eq(Task::getDueDate, dueDate);
            } catch (Exception e) {
                log.warn("截止日期格式错误，dueDate：{}", finalRequest.getDueDate());
            }
        }
        if (StrUtil.isNotBlank(finalRequest.getKeyword())) {
            queryWrapper.like(Task::getTitle, finalRequest.getKeyword().trim());
        }

        // 待办在前，优先级高的在前，创建时间倒序
        queryWrapper.orderByAsc(Task::getStatus)
                .orderByAsc(Task::getPriority)
                .orderByDesc(Task::getCreateTime);

        IPage<Task> page = new Page<>(current, size);
        IPage<Task> taskPage = taskMapper.selectPage(page, queryWrapper);

        Map<Long, SubjectVO> subjectMap = buildSubjectMap();
        List<TaskVO> voList = new ArrayList<>();
        if (taskPage.getRecords() != null && !taskPage.getRecords().isEmpty()) {
            Map<Long, String> lessonTitleMap = buildLessonTitleMap(taskPage.getRecords());
            voList = taskPage.getRecords().stream()
                    .map(task -> convertToVO(task, subjectMap, lessonTitleMap))
                    .collect(Collectors.toList());
        }

        return PageResult.of(taskPage.getTotal(), voList, current, size);
    }

    @Override
    public List<TaskVO> listToday(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }

        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getUserId, userId)
                .eq(Task::getDueDate, LocalDate.now())
                .orderByAsc(Task::getStatus)
                .orderByAsc(Task::getPriority)
                .orderByDesc(Task::getCreateTime);

        List<Task> tasks = taskMapper.selectList(queryWrapper);
        if (tasks == null || tasks.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, SubjectVO> subjectMap = buildSubjectMap();
        Map<Long, String> lessonTitleMap = buildLessonTitleMap(tasks);
        return tasks.stream()
                .map(task -> convertToVO(task, subjectMap, lessonTitleMap))
                .collect(Collectors.toList());
    }

    /**
     * 查询任务并校验权限（任务必须存在且属于当前用户）
     *
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return 任务实体
     */
    private Task getTaskAndCheckPermission(Long userId, Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "任务不存在");
        }
        if (!task.getUserId().equals(userId)) {
            log.warn("用户尝试访问他人任务，用户ID：{}，任务ID：{}，任务所属用户ID：{}",
                    userId, taskId, task.getUserId());
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "任务不存在");
        }
        return task;
    }

    /**
     * 构建学科ID到学科信息的映射
     *
     * @return 学科映射
     */
    private Map<Long, SubjectVO> buildSubjectMap() {
        List<SubjectVO> subjects = subjectService.listAll();
        Map<Long, SubjectVO> map = new HashMap<>();
        if (subjects != null) {
            for (SubjectVO subject : subjects) {
                map.put(subject.getId(), subject);
            }
        }
        return map;
    }

    /**
     * 构建课时ID到课时名称的映射
     *
     * @param tasks 任务列表
     * @return 课时ID → 课时名称
     */
    private Map<Long, String> buildLessonTitleMap(List<Task> tasks) {
        Map<Long, String> map = new HashMap<>();
        if (tasks == null || tasks.isEmpty()) {
            return map;
        }
        List<Long> lessonIds = tasks.stream()
                .filter(task -> task.getLessonId() != null)
                .map(Task::getLessonId)
                .distinct()
                .collect(Collectors.toList());
        if (lessonIds.isEmpty()) {
            return map;
        }
        List<TextbookLesson> lessons = textbookLessonMapper.selectList(
                new LambdaQueryWrapper<TextbookLesson>().in(TextbookLesson::getId, lessonIds));
        if (lessons != null) {
            for (TextbookLesson lesson : lessons) {
                map.put(lesson.getId(), lesson.getTitle());
            }
        }
        return map;
    }

    /**
     * 将任务实体转换为视图对象（填充学科名称、颜色与关联课时名称）
     *
     * @param task           任务实体
     * @param subjectMap     学科映射
     * @param lessonTitleMap 课时ID到课时名称的映射
     * @return 任务视图对象
     */
    private TaskVO convertToVO(Task task, Map<Long, SubjectVO> subjectMap, Map<Long, String> lessonTitleMap) {
        if (task == null) {
            return null;
        }
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        if (task.getSubjectId() != null && subjectMap != null) {
            SubjectVO subject = subjectMap.get(task.getSubjectId());
            if (subject != null) {
                vo.setSubjectName(subject.getName());
                vo.setSubjectColor(subject.getColor());
                vo.setSubjectIcon(subject.getIcon());
            }
        }
        if (task.getLessonId() != null && lessonTitleMap != null) {
            vo.setLessonTitle(lessonTitleMap.get(task.getLessonId()));
        }
        return vo;
    }
}