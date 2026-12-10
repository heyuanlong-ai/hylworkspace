package com.example.diary.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.dto.request.DiaryAddRequest;
import com.example.diary.dto.request.DiaryPageRequest;
import com.example.diary.dto.request.DiaryUpdateRequest;
import com.example.diary.dto.response.DiaryStatsVO;
import com.example.diary.dto.response.DiaryVO;
import com.example.diary.entity.Diary;
import com.example.diary.entity.Task;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.DiaryMapper;
import com.example.diary.mapper.TaskMapper;
import com.example.diary.service.SubjectService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DiaryServiceImpl 单元测试
 * 使用Mockito隔离数据库，验证业务逻辑与权限校验
 *
 * @author diary-system
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("日记服务业务逻辑测试")
class DiaryServiceImplTest {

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
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), Diary.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), Task.class);
    }

    @Mock
    private DiaryMapper diaryMapper;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private SubjectService subjectService;

    @InjectMocks
    private DiaryServiceImpl diaryService;

    @Test
    @DisplayName("新增日记成功时返回日记ID")
    void addDiary_shouldReturnId() {
        DiaryAddRequest request = new DiaryAddRequest();
        request.setTitle("今日工作");
        request.setContent("完成登录接口");

        when(diaryMapper.insert(any(Diary.class))).thenAnswer(invocation -> {
            Diary diary = invocation.getArgument(0);
            diary.setId(1001L);
            return 1;
        });

        Long diaryId = diaryService.addDiary(1L, request);

        assertEquals(1001L, diaryId);
        verify(diaryMapper).insert(any(Diary.class));
    }

    @Test
    @DisplayName("新增日记时用户ID非法则抛出业务异常")
    void addDiary_shouldThrowWhenUserIdInvalid() {
        DiaryAddRequest request = new DiaryAddRequest();
        request.setTitle("今日工作");
        request.setContent("内容");

        assertThrows(BusinessException.class, () -> diaryService.addDiary(null, request));
        assertThrows(BusinessException.class, () -> diaryService.addDiary(0L, request));
        verify(diaryMapper, never()).insert(any(Diary.class));
    }

    @Test
    @DisplayName("新增日记时插入失败则抛出业务异常")
    void addDiary_shouldThrowWhenInsertFailed() {
        DiaryAddRequest request = new DiaryAddRequest();
        request.setTitle("今日工作");
        request.setContent("内容");

        when(diaryMapper.insert(any(Diary.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> diaryService.addDiary(1L, request));
    }

    @Test
    @DisplayName("更新不存在的日记时抛出业务异常")
    void updateDiary_shouldThrowWhenDiaryNotExist() {
        DiaryUpdateRequest request = new DiaryUpdateRequest();
        request.setId(999L);
        request.setTitle("标题");
        request.setContent("内容");

        when(diaryMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> diaryService.updateDiary(1L, request));
    }

    @Test
    @DisplayName("更新他人日记时抛出业务异常，防止越权")
    void updateDiary_shouldThrowWhenNotOwner() {
        DiaryUpdateRequest request = new DiaryUpdateRequest();
        request.setId(10L);
        request.setTitle("标题");
        request.setContent("内容");

        Diary diary = new Diary();
        diary.setId(10L);
        diary.setUserId(2L);
        when(diaryMapper.selectById(10L)).thenReturn(diary);

        assertThrows(BusinessException.class, () -> diaryService.updateDiary(1L, request));
        verify(diaryMapper, never()).updateById(any(Diary.class));
    }

    @Test
    @DisplayName("删除他人日记时抛出业务异常，防止越权")
    void deleteDiary_shouldThrowWhenNotOwner() {
        Diary diary = new Diary();
        diary.setId(10L);
        diary.setUserId(2L);
        when(diaryMapper.selectById(10L)).thenReturn(diary);

        assertThrows(BusinessException.class, () -> diaryService.deleteDiary(1L, 10L));
        verify(diaryMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("分页查询请求为空时使用默认分页参数")
    void pageDiary_shouldHandleNullRequest() {
        Page<Diary> page = new Page<>(1, 10);
        page.setTotal(0);
        page.setRecords(new ArrayList<>());
        doReturn(page).when(diaryMapper).selectPage(any(IPage.class), any());

        PageResult<DiaryVO> result = diaryService.pageDiary(1L, null);

        assertNotNull(result);
        assertEquals(0L, result.getTotal());
        assertEquals(1L, result.getCurrent());
        assertEquals(10L, result.getSize());
    }

    @Test
    @DisplayName("分页查询返回正确的总数与转换后的数据")
    void pageDiary_shouldReturnConvertedRecords() {
        Diary diary = new Diary();
        diary.setId(1L);
        diary.setUserId(1L);
        diary.setTitle("今日工作");
        diary.setContent("内容");
        diary.setMood(1);

        Page<Diary> page = new Page<>(1, 10);
        page.setTotal(1);
        page.setRecords(List.of(diary));
        doReturn(page).when(diaryMapper).selectPage(any(IPage.class), any());

        PageResult<DiaryVO> result = diaryService.pageDiary(1L, new DiaryPageRequest());

        assertEquals(1L, result.getTotal());
        assertEquals(1L, result.getPages());
        assertEquals(1, result.getRecords().size());
        assertEquals("今日工作", result.getRecords().get(0).getTitle());
    }

    @Test
    @DisplayName("今日无日记时返回空列表")
    void getTodayDiaries_shouldReturnEmptyList() {
        when(diaryMapper.selectList(any())).thenReturn(new ArrayList<>());

        List<DiaryVO> result = diaryService.getTodayDiaries(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("今日有日记时按置顶和时间排序返回")
    void getTodayDiaries_shouldReturnRecords() {
        Diary diary = new Diary();
        diary.setId(1L);
        diary.setUserId(1L);
        diary.setTitle("今天做了什么");
        diary.setContent("完成了接口开发");
        when(diaryMapper.selectList(any())).thenReturn(List.of(diary));

        List<DiaryVO> result = diaryService.getTodayDiaries(1L);

        assertEquals(1, result.size());
        assertEquals("今天做了什么", result.get(0).getTitle());
    }

    @Test
    @DisplayName("今日日记查询时用户ID非法则抛出业务异常")
    void getTodayDiaries_shouldThrowWhenUserIdInvalid() {
        assertThrows(BusinessException.class, () -> diaryService.getTodayDiaries(null));
        assertThrows(BusinessException.class, () -> diaryService.getTodayDiaries(0L));
    }

    @Test
    @DisplayName("统计接口正确汇总总数、工时、月份和标签")
    void getDiaryStats_shouldAggregateData() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCount", 3L);
        summary.put("totalHours", new BigDecimal("24.5"));
        when(diaryMapper.selectSummaryByUser(1L)).thenReturn(summary);

        Map<String, Object> monthRow = new HashMap<>();
        monthRow.put("month", "2026-12");
        monthRow.put("count", 3L);
        monthRow.put("hours", new BigDecimal("24.5"));
        when(diaryMapper.selectMonthStatsByUser(1L)).thenReturn(List.of(monthRow));

        Diary diary1 = new Diary();
        diary1.setTags("开发,联调");
        Diary diary2 = new Diary();
        diary2.setTags("开发");
        Diary diary3 = new Diary();
        diary3.setTags(null);
        when(diaryMapper.selectList(any())).thenReturn(List.of(diary1, diary2, diary3));

        DiaryStatsVO stats = diaryService.getDiaryStats(1L);

        assertEquals(3L, stats.getTotalCount());
        assertEquals(new BigDecimal("24.5"), stats.getTotalHours());
        assertEquals(1, stats.getMonthStats().size());
        assertEquals("2026-12", stats.getMonthStats().get(0).getMonth());
        assertEquals(2, stats.getTagStats().size());
        assertEquals("开发", stats.getTagStats().get(0).getTag());
        assertEquals(2L, stats.getTagStats().get(0).getCount());
    }

    @Test
    @DisplayName("统计接口在数据库返回空值时不抛空指针")
    void getDiaryStats_shouldHandleNullData() {
        when(diaryMapper.selectSummaryByUser(1L)).thenReturn(null);
        when(diaryMapper.selectMonthStatsByUser(1L)).thenReturn(null);
        when(diaryMapper.selectList(any())).thenReturn(null);

        DiaryStatsVO stats = diaryService.getDiaryStats(1L);

        assertEquals(0L, stats.getTotalCount());
        assertEquals(BigDecimal.ZERO, stats.getTotalHours());
        assertTrue(stats.getMonthStats().isEmpty());
        assertTrue(stats.getTagStats().isEmpty());
    }
}