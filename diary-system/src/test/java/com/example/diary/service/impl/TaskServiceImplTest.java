package com.example.diary.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.dto.request.TaskAddRequest;
import com.example.diary.dto.request.TaskQueryRequest;
import com.example.diary.dto.request.TaskUpdateRequest;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.dto.response.TaskVO;
import com.example.diary.entity.Task;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.TaskMapper;
import com.example.diary.service.SubjectService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TaskServiceImpl 单元测试
 * 使用Mockito隔离数据库，验证学习任务的增删改查与权限校验
 *
 * @author diary-system
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学习任务服务业务逻辑测试")
class TaskServiceImplTest {

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private SubjectService subjectService;

    @InjectMocks
    private TaskServiceImpl taskService;

    /**
     * 初始化实体元数据缓存
     * LambdaQueryWrapper 解析列名依赖 TableInfo 缓存，脱离Spring容器时需要手动注册
     */
    @BeforeAll
    static void initTableInfoCache() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setDbConfig(new GlobalConfig.DbConfig());
        globalConfig.setSqlInjector(new DefaultSqlInjector());
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), Task.class);
    }

    @Test
    @DisplayName("新增任务时补齐默认截止日期、优先级与星星数")
    void addTask_shouldFillDefaults() {
        TaskAddRequest request = new TaskAddRequest();
        request.setSubjectId(2L);
        request.setTitle("数学练习册 P12");
        when(taskMapper.insert(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(9L);
            return 1;
        });

        Long taskId = taskService.addTask(1L, request);

        assertEquals(9L, taskId);
        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        Task saved = captor.getValue();
        assertEquals(1L, saved.getUserId());
        assertEquals(2L, saved.getSubjectId());
        assertEquals("数学练习册 P12", saved.getTitle());
        assertEquals(LocalDate.now(), saved.getDueDate());
        assertEquals(0, saved.getStatus());
        assertEquals(2, saved.getPriority());
        assertEquals(1, saved.getRewardStar());
    }

    @Test
    @DisplayName("新增任务时用户ID非法则抛出业务异常")
    void addTask_shouldThrowWhenUserIdInvalid() {
        TaskAddRequest request = new TaskAddRequest();
        request.setTitle("口算 50 题");

        assertThrows(BusinessException.class, () -> taskService.addTask(null, request));
        assertThrows(BusinessException.class, () -> taskService.addTask(0L, request));
        verify(taskMapper, never()).insert(any(Task.class));
    }

    @Test
    @DisplayName("新增任务请求体为空时抛出业务异常")
    void addTask_shouldThrowWhenRequestNull() {
        assertThrows(BusinessException.class, () -> taskService.addTask(1L, null));
        verify(taskMapper, never()).insert(any(Task.class));
    }

    @Test
    @DisplayName("新增任务写入失败时抛出业务异常")
    void addTask_shouldThrowWhenInsertFailed() {
        TaskAddRequest request = new TaskAddRequest();
        request.setTitle("背古诗");
        when(taskMapper.insert(any(Task.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> taskService.addTask(1L, request));
    }

    @Test
    @DisplayName("更新任务时保留未传入的截止日期与优先级")
    void updateTask_shouldKeepUnchangedFields() {
        Task task = buildTask(3L, 1L, 0);
        task.setDueDate(LocalDate.of(2026, 12, 1));
        task.setPriority(1);
        when(taskMapper.selectById(3L)).thenReturn(task);
        when(taskMapper.updateById(any(Task.class))).thenReturn(1);

        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setId(3L);
        request.setSubjectId(2L);
        request.setTitle("数学练习册 P13");
        request.setDetail("进位加法 10 题");

        taskService.updateTask(1L, request);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).updateById(captor.capture());
        Task updated = captor.getValue();
        assertEquals("数学练习册 P13", updated.getTitle());
        assertEquals(LocalDate.of(2026, 12, 1), updated.getDueDate());
        assertEquals(1, updated.getPriority());
    }

    @Test
    @DisplayName("更新任务时任务不存在则抛出业务异常")
    void updateTask_shouldThrowWhenTaskNotExist() {
        when(taskMapper.selectById(3L)).thenReturn(null);

        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setId(3L);
        request.setTitle("数学练习册 P13");

        assertThrows(BusinessException.class, () -> taskService.updateTask(1L, request));
        verify(taskMapper, never()).updateById(any(Task.class));
    }

    @Test
    @DisplayName("更新任务时非任务归属人则抛出业务异常")
    void updateTask_shouldThrowWhenNotOwner() {
        when(taskMapper.selectById(3L)).thenReturn(buildTask(3L, 2L, 0));

        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setId(3L);
        request.setTitle("数学练习册 P13");

        assertThrows(BusinessException.class, () -> taskService.updateTask(1L, request));
        verify(taskMapper, never()).updateById(any(Task.class));
    }

    @Test
    @DisplayName("更新任务时缺少任务ID则抛出业务异常")
    void updateTask_shouldThrowWhenIdMissing() {
        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setTitle("数学练习册 P13");

        assertThrows(BusinessException.class, () -> taskService.updateTask(1L, request));
        assertThrows(BusinessException.class, () -> taskService.updateTask(1L, null));
    }

    @Test
    @DisplayName("删除任务时校验归属并执行逻辑删除")
    void deleteTask_shouldDeleteWhenOwner() {
        when(taskMapper.selectById(3L)).thenReturn(buildTask(3L, 1L, 0));
        when(taskMapper.deleteById(3L)).thenReturn(1);

        taskService.deleteTask(1L, 3L);

        verify(taskMapper).deleteById(3L);
    }

    @Test
    @DisplayName("删除任务时非归属人则抛出业务异常且不删除")
    void deleteTask_shouldThrowWhenNotOwner() {
        when(taskMapper.selectById(3L)).thenReturn(buildTask(3L, 2L, 0));

        assertThrows(BusinessException.class, () -> taskService.deleteTask(1L, 3L));
        verify(taskMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("待办任务打卡后变为已完成并记录完成时间")
    void toggleTask_shouldMarkDone() {
        Task task = buildTask(3L, 1L, 0);
        when(taskMapper.selectById(3L)).thenReturn(task);
        when(taskMapper.updateById(any(Task.class))).thenReturn(1);
        when(subjectService.listAll()).thenReturn(new ArrayList<>());

        TaskVO vo = taskService.toggleTask(1L, 3L);

        assertEquals(1, vo.getStatus());
        assertNotNull(vo.getFinishTime());
    }

    @Test
    @DisplayName("已完成任务再次打卡后回到待办并清空完成时间")
    void toggleTask_shouldMarkTodo() {
        Task task = buildTask(3L, 1L, 1);
        task.setFinishTime(LocalDateTime.of(2026, 12, 2, 8, 30));
        when(taskMapper.selectById(3L)).thenReturn(task);
        when(taskMapper.updateById(any(Task.class))).thenReturn(1);
        when(subjectService.listAll()).thenReturn(new ArrayList<>());

        TaskVO vo = taskService.toggleTask(1L, 3L);

        assertEquals(0, vo.getStatus());
        assertNull(vo.getFinishTime());
    }

    @Test
    @DisplayName("任务详情填充学科名称、颜色与图标")
    void getTaskDetail_shouldFillSubjectInfo() {
        Task task = buildTask(3L, 1L, 0);
        task.setSubjectId(2L);
        when(taskMapper.selectById(3L)).thenReturn(task);
        when(subjectService.listAll()).thenReturn(List.of(buildSubjectVO(2L, "数学", "#4f8cff", "🔢")));

        TaskVO vo = taskService.getTaskDetail(1L, 3L);

        assertEquals(3L, vo.getId());
        assertEquals("数学", vo.getSubjectName());
        assertEquals("#4f8cff", vo.getSubjectColor());
        assertEquals("🔢", vo.getSubjectIcon());
    }

    @Test
    @DisplayName("查看他人任务详情时抛出业务异常")
    void getTaskDetail_shouldThrowWhenNotOwner() {
        when(taskMapper.selectById(3L)).thenReturn(buildTask(3L, 2L, 0));

        assertThrows(BusinessException.class, () -> taskService.getTaskDetail(1L, 3L));
    }

    @Test
    @DisplayName("分页查询未传参数时使用默认页码与每页条数")
    void pageTask_shouldUseDefaultPaging() {
        Page<Task> page = new Page<>(1, 20);
        page.setTotal(1L);
        page.setRecords(List.of(buildTask(3L, 1L, 0)));
        doReturn(page).when(taskMapper).selectPage(any(IPage.class), any());
        when(subjectService.listAll()).thenReturn(new ArrayList<>());

        PageResult<TaskVO> result = taskService.pageTask(1L, null);

        assertEquals(1L, result.getCurrent());
        assertEquals(20L, result.getSize());
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("分页查询时页码兜底且每页条数上限为100")
    void pageTask_shouldClampPaging() {
        Page<Task> page = new Page<>(1, 100);
        page.setTotal(0L);
        page.setRecords(new ArrayList<>());
        doReturn(page).when(taskMapper).selectPage(any(IPage.class), any());
        when(subjectService.listAll()).thenReturn(new ArrayList<>());

        TaskQueryRequest request = new TaskQueryRequest();
        request.setCurrent(0L);
        request.setSize(500L);
        request.setStatus(0);
        request.setSubjectId(2L);
        request.setDueDate("2026-12-02");
        request.setKeyword("练习册");

        PageResult<TaskVO> result = taskService.pageTask(1L, request);

        assertEquals(1L, result.getCurrent());
        assertEquals(100L, result.getSize());
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("分页查询时用户ID非法则抛出业务异常")
    void pageTask_shouldThrowWhenUserIdInvalid() {
        assertThrows(BusinessException.class, () -> taskService.pageTask(0L, new TaskQueryRequest()));
    }

    @Test
    @DisplayName("今日任务为空时返回空列表")
    void listToday_shouldReturnEmptyList() {
        when(taskMapper.selectList(any())).thenReturn(null);

        List<TaskVO> result = taskService.listToday(1L);

        assertTrue(result.isEmpty());
        verify(subjectService, never()).listAll();
    }

    @Test
    @DisplayName("今日任务按学科映射返回视图对象")
    void listToday_shouldReturnRecords() {
        Task task = buildTask(3L, 1L, 0);
        task.setSubjectId(2L);
        when(taskMapper.selectList(any())).thenReturn(List.of(task));
        when(subjectService.listAll()).thenReturn(List.of(buildSubjectVO(2L, "数学", "#4f8cff", "🔢")));

        List<TaskVO> result = taskService.listToday(1L);

        assertEquals(1, result.size());
        assertEquals("数学", result.get(0).getSubjectName());
    }

    @Test
    @DisplayName("今日任务查询时未登录用户抛出业务异常")
    void listToday_shouldThrowWhenUserIdInvalid() {
        assertThrows(BusinessException.class, () -> taskService.listToday(null));
        assertThrows(BusinessException.class, () -> taskService.listToday(0L));
    }

    /**
     * 构造任务实体
     *
     * @param id     任务ID
     * @param userId 所属用户ID
     * @param status 状态
     * @return 任务实体
     */
    private Task buildTask(Long id, Long userId, Integer status) {
        Task task = new Task();
        task.setId(id);
        task.setUserId(userId);
        task.setTitle("数学练习册 P12");
        task.setDueDate(LocalDate.now());
        task.setStatus(status);
        task.setPriority(2);
        task.setRewardStar(1);
        return task;
    }

    /**
     * 构造学科视图对象
     *
     * @param id    学科ID
     * @param name  学科名称
     * @param color 主题色
     * @param icon  图标
     * @return 学科视图对象
     */
    private SubjectVO buildSubjectVO(Long id, String name, String color, String icon) {
        SubjectVO vo = new SubjectVO();
        vo.setId(id);
        vo.setName(name);
        vo.setColor(color);
        vo.setIcon(icon);
        return vo;
    }
}