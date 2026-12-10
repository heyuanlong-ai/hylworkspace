package com.example.diary.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.dto.request.ExamMockUpdateRequest;
import com.example.diary.dto.request.ExamPlanCheckRequest;
import com.example.diary.dto.request.ExamPlanQueryRequest;
import com.example.diary.dto.request.ExamRecallUpdateRequest;
import com.example.diary.dto.response.*;
import com.example.diary.entity.ExamMaterial;
import com.example.diary.entity.ExamMock;
import com.example.diary.entity.ExamPlan;
import com.example.diary.entity.ExamRecall;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.ExamMaterialMapper;
import com.example.diary.mapper.ExamMockMapper;
import com.example.diary.mapper.ExamPlanMapper;
import com.example.diary.mapper.ExamRecallMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ExamServiceImpl 单元测试
 * 使用Mockito隔离数据库，验证看板统计、打卡、1-2-4-7 天背诵复盘与资料清单
 *
 * @author diary-system
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("教资备考服务业务逻辑测试")
class ExamServiceImplTest {

    @Mock
    private ExamPlanMapper examPlanMapper;

    @Mock
    private ExamRecallMapper examRecallMapper;

    @Mock
    private ExamMockMapper examMockMapper;

    @Mock
    private ExamMaterialMapper examMaterialMapper;

    @InjectMocks
    private ExamServiceImpl examService;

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
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, ExamPlan.class);
        TableInfoHelper.initTableInfo(assistant, ExamRecall.class);
        TableInfoHelper.initTableInfo(assistant, ExamMock.class);
        TableInfoHelper.initTableInfo(assistant, ExamMaterial.class);
    }

    @Test
    @DisplayName("看板在无统计数据时返回零值并给出笔试日期")
    void getOverview_shouldReturnZeroStats() {
        when(examPlanMapper.selectPlanStats(1L)).thenReturn(null);
        when(examMockMapper.selectCount(any())).thenReturn(0L);
        when(examRecallMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(examPlanMapper.selectList(any())).thenReturn(new ArrayList<>());

        ExamOverviewVO overview = examService.getOverview(1L);

        assertEquals(0, overview.getPlanDays());
        assertEquals(0, overview.getDoneDays());
        assertEquals(0.0, overview.getRate());
        assertEquals(0, overview.getMockTotal());
        assertEquals(0, overview.getRecallTotal());
        assertEquals(LocalDate.of(2027, 3, 13), overview.getExamDate());
        assertTrue(overview.getDaysLeft() >= 0);
    }

    @Test
    @DisplayName("看板按统计结果计算完成率、模考与背诵进度")
    void getOverview_shouldAggregateStats() {
        ExamOverviewVO stats = new ExamOverviewVO();
        stats.setPlanDays(10);
        stats.setDoneDays(3);
        stats.setMissDays(1);
        stats.setTodoDays(6);
        stats.setSubject1Total(4);
        stats.setSubject1Done(1);
        stats.setSubject2Total(4);
        stats.setSubject2Done(2);
        stats.setPlanHours(15.0);
        stats.setActualHours(4.5);
        when(examPlanMapper.selectPlanStats(1L)).thenReturn(stats);
        when(examMockMapper.selectCount(any())).thenReturn(10L, 3L);

        ExamRecall dueRecall = new ExamRecall();
        dueRecall.setId(1L);
        dueRecall.setUserId(1L);
        dueRecall.setSeq(1);
        dueRecall.setMastery("C");
        dueRecall.setFirstDate(LocalDate.now().minusDays(2));
        ExamRecall newRecall = new ExamRecall();
        newRecall.setId(2L);
        newRecall.setUserId(1L);
        newRecall.setSeq(2);
        newRecall.setMastery("A");
        newRecall.setFirstDate(LocalDate.now());
        when(examRecallMapper.selectList(any())).thenReturn(List.of(newRecall, dueRecall));

        ExamPlan todayPlan = new ExamPlan();
        todayPlan.setSeq(7);
        todayPlan.setStage("阶段2 强化刷题");
        todayPlan.setPlanDate(LocalDate.now());
        when(examPlanMapper.selectList(any())).thenReturn(List.of(todayPlan));

        ExamOverviewVO overview = examService.getOverview(1L);

        assertEquals(10, overview.getPlanDays());
        assertEquals(3, overview.getDoneDays());
        assertEquals(30.0, overview.getRate());
        assertEquals(10, overview.getMockTotal());
        assertEquals(3, overview.getMockDone());
        assertEquals(2, overview.getRecallTotal());
        assertEquals(2, overview.getRecallDone());
        assertEquals(1, overview.getRecallDue());
        assertEquals(7, overview.getTodaySeq());
        assertEquals("阶段2 强化刷题", overview.getTodayStage());
        assertEquals(4, overview.getSubject1Total());
    }

    @Test
    @DisplayName("看板查询时用户ID非法则抛出业务异常")
    void getOverview_shouldThrowWhenUserIdInvalid() {
        assertThrows(BusinessException.class, () -> examService.getOverview(null));
        assertThrows(BusinessException.class, () -> examService.getOverview(0L));
    }

    @Test
    @DisplayName("当日无计划时返回null")
    void getDayPlan_shouldReturnNullWhenNoPlan() {
        when(examPlanMapper.selectList(any())).thenReturn(new ArrayList<>());

        assertNull(examService.getDayPlan(1L, LocalDate.now()));
    }

    @Test
    @DisplayName("补打卡时标记为补打卡")
    void getDayPlan_shouldMarkMakeup() {
        ExamPlan plan = buildPlan(1L, 1L, 1, LocalDate.now().minusDays(3));
        when(examPlanMapper.selectList(any())).thenReturn(List.of(plan));

        ExamPlanVO vo = examService.getDayPlan(1L, LocalDate.now().minusDays(3));

        assertEquals(1L, vo.getId());
        assertTrue(vo.getMakeup());
    }

    @Test
    @DisplayName("当天打卡的计划不标记为补打卡")
    void getDayPlan_shouldNotMarkMakeupToday() {
        ExamPlan plan = buildPlan(1L, 1L, 1, LocalDate.now());
        when(examPlanMapper.selectList(any())).thenReturn(List.of(plan));

        ExamPlanVO vo = examService.getDayPlan(1L, LocalDate.now());

        assertFalse(vo.getMakeup());
    }

    @Test
    @DisplayName("计划分页未传参数时默认一次返回200条")
    void pagePlan_shouldUseDefaultSize() {
        Page<ExamPlan> page = new Page<>(1, 200);
        page.setTotal(102L);
        page.setRecords(List.of(buildPlan(1L, 1L, 0, LocalDate.now())));
        doReturn(page).when(examPlanMapper).selectPage(any(IPage.class), any());

        PageResult<ExamPlanVO> result = examService.pagePlan(1L, null);

        assertEquals(1L, result.getCurrent());
        assertEquals(200L, result.getSize());
        assertEquals(102L, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("计划分页按请求页码与条数查询")
    void pagePlan_shouldUseRequestPaging() {
        Page<ExamPlan> page = new Page<>(2, 20);
        page.setTotal(0L);
        page.setRecords(new ArrayList<>());
        doReturn(page).when(examPlanMapper).selectPage(any(IPage.class), any());

        ExamPlanQueryRequest request = new ExamPlanQueryRequest();
        request.setCurrent(2L);
        request.setSize(20L);
        request.setStage("阶段1 基础筑基");
        request.setSubject("科一");
        request.setStatus(1);

        PageResult<ExamPlanVO> result = examService.pagePlan(1L, request);

        assertEquals(2L, result.getCurrent());
        assertEquals(20L, result.getSize());
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("打卡时计划不存在则抛出业务异常")
    void checkPlan_shouldThrowWhenPlanNotExist() {
        when(examPlanMapper.selectById(5L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> examService.checkPlan(1L, 5L, buildCheckRequest(1)));
        verify(examPlanMapper, never()).updateById(any(ExamPlan.class));
    }

    @Test
    @DisplayName("打卡时非计划归属人则抛出业务异常")
    void checkPlan_shouldThrowWhenNotOwner() {
        when(examPlanMapper.selectById(5L)).thenReturn(buildPlan(5L, 2L, 0, LocalDate.now()));

        assertThrows(BusinessException.class, () -> examService.checkPlan(1L, 5L, buildCheckRequest(1)));
        verify(examPlanMapper, never()).updateById(any(ExamPlan.class));
    }

    @Test
    @DisplayName("打卡时参数缺失抛出业务异常")
    void checkPlan_shouldThrowWhenParamInvalid() {
        ExamPlanCheckRequest request = new ExamPlanCheckRequest();

        assertThrows(BusinessException.class, () -> examService.checkPlan(1L, null, request));
        assertThrows(BusinessException.class, () -> examService.checkPlan(1L, 5L, null));
        assertThrows(BusinessException.class, () -> examService.checkPlan(1L, 5L, request));
        verify(examPlanMapper, never()).updateById(any(ExamPlan.class));
    }

    @Test
    @DisplayName("打卡成功更新状态、实际时长与笔记")
    void checkPlan_shouldUpdatePlan() {
        ExamPlan plan = buildPlan(5L, 1L, 0, LocalDate.now());
        when(examPlanMapper.selectById(5L)).thenReturn(plan);
        when(examPlanMapper.updateById(any(ExamPlan.class))).thenReturn(1);

        ExamPlanCheckRequest request = new ExamPlanCheckRequest();
        request.setDone(1);
        request.setActualHours(new BigDecimal("1.5"));
        request.setNote("教育观三条已背熟");

        ExamPlanVO vo = examService.checkPlan(1L, 5L, request);

        assertEquals(1, vo.getDone());
        assertEquals(new BigDecimal("1.5"), vo.getActualHours());
        assertEquals("教育观三条已背熟", vo.getNote());
        verify(examPlanMapper).updateById(any(ExamPlan.class));
    }

    @Test
    @DisplayName("背诵列表仅返回今日应复习条目")
    void listRecall_shouldFilterDueItems() {
        ExamRecall due = buildRecall(1L, 1L, 1, "C", LocalDate.now().minusDays(2));
        ExamRecall future = buildRecall(2L, 1L, 2, "A", LocalDate.now());
        when(examRecallMapper.selectList(any())).thenReturn(List.of(future, due));

        List<ExamRecallVO> result = examService.listRecall(1L, true);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getSeq());
        assertEquals("第2天", result.get(0).getNextReviewStage());
        assertTrue(result.get(0).getReviewDue());
    }

    @Test
    @DisplayName("背诵列表按待复习优先排序并返回全部条目")
    void listRecall_shouldReturnAllSorted() {
        ExamRecall due = buildRecall(1L, 1L, 1, "C", LocalDate.now().minusDays(2));
        ExamRecall future = buildRecall(2L, 1L, 2, "A", LocalDate.now());
        when(examRecallMapper.selectList(any())).thenReturn(List.of(future, due));

        List<ExamRecallVO> result = examService.listRecall(1L, false);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getSeq());
        assertFalse(result.get(1).getReviewDue());
    }

    @Test
    @DisplayName("背诵列表查询时用户ID非法则抛出业务异常")
    void listRecall_shouldThrowWhenUserIdInvalid() {
        assertThrows(BusinessException.class, () -> examService.listRecall(0L, true));
    }

    @Test
    @DisplayName("背诵条目不存在时更新抛出业务异常")
    void updateRecall_shouldThrowWhenNotExist() {
        when(examRecallMapper.selectById(9L)).thenReturn(null);

        assertThrows(BusinessException.class,
                () -> examService.updateRecall(1L, 9L, buildRecallRequest(LocalDate.now())));
        verify(examRecallMapper, never()).updateById(any(ExamRecall.class));
    }

    @Test
    @DisplayName("非背诵条目归属人更新时抛出业务异常")
    void updateRecall_shouldThrowWhenNotOwner() {
        ExamRecall recall = buildRecall(9L, 2L, 1, null, null);
        when(examRecallMapper.selectById(9L)).thenReturn(recall);

        assertThrows(BusinessException.class,
                () -> examService.updateRecall(1L, 9L, buildRecallRequest(LocalDate.now())));
        verify(examRecallMapper, never()).updateById(any(ExamRecall.class));
    }

    @Test
    @DisplayName("更新背诵进度后按1-2-4-7天规则推算下一轮")
    void updateRecall_shouldApplyChanges() {
        ExamRecall recall = buildRecall(9L, 1L, 1, null, null);
        when(examRecallMapper.selectById(9L)).thenReturn(recall);
        when(examRecallMapper.updateById(any(ExamRecall.class))).thenReturn(1);

        LocalDate firstDate = LocalDate.now().minusDays(1);
        ExamRecallUpdateRequest request = buildRecallRequest(firstDate);
        request.setMastery("B");

        ExamRecallVO vo = examService.updateRecall(1L, 9L, request);

        assertEquals(firstDate, vo.getFirstDate());
        assertEquals("B", vo.getMastery());
        assertEquals("第2天", vo.getNextReviewStage());
        assertEquals(firstDate.plusDays(2), vo.getNextReviewDate());
        assertFalse(vo.getReviewDue());
    }

    @Test
    @DisplayName("模考记录按序号返回")
    void listMock_shouldReturnRecords() {
        ExamMock mock = new ExamMock();
        mock.setId(1L);
        mock.setUserId(1L);
        mock.setSeq(1);
        mock.setMockType("真题");
        mock.setScore1(new BigDecimal("92"));
        when(examMockMapper.selectList(any())).thenReturn(List.of(mock));

        List<ExamMockVO> result = examService.listMock(1L);

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("92"), result.get(0).getScore1());
    }

    @Test
    @DisplayName("非模考记录归属人更新时抛出业务异常")
    void updateMock_shouldThrowWhenNotOwner() {
        ExamMock mock = buildMock(3L, 2L);
        when(examMockMapper.selectById(3L)).thenReturn(mock);

        assertThrows(BusinessException.class, () -> examService.updateMock(1L, 3L, new ExamMockUpdateRequest()));
        verify(examMockMapper, never()).updateById(any(ExamMock.class));
    }

    @Test
    @DisplayName("更新模考记录写入分数与复盘内容")
    void updateMock_shouldApplyScores() {
        ExamMock mock = buildMock(3L, 1L);
        when(examMockMapper.selectById(3L)).thenReturn(mock);
        when(examMockMapper.updateById(any(ExamMock.class))).thenReturn(1);

        ExamMockUpdateRequest request = new ExamMockUpdateRequest();
        request.setScore1(new BigDecimal("92"));
        request.setScore2(new BigDecimal("88"));
        request.setHandwritten(1);
        request.setProblem("材料题答题结构不完整");
        request.setNextAction("重背德育原则");

        ExamMockVO vo = examService.updateMock(1L, 3L, request);

        assertEquals(new BigDecimal("92"), vo.getScore1());
        assertEquals(new BigDecimal("88"), vo.getScore2());
        assertEquals(1, vo.getHandwritten());
        assertEquals("材料题答题结构不完整", vo.getProblem());
    }

    @Test
    @DisplayName("资料清单返回全部条目")
    void listMaterial_shouldReturnRecords() {
        ExamMaterial material = buildMaterial(1L, 1L, "待办");
        when(examMaterialMapper.selectList(any())).thenReturn(List.of(material));

        List<ExamMaterialVO> result = examService.listMaterial(1L, null);

        assertEquals(1, result.size());
        assertEquals("考试大纲", result.get(0).getName());
    }

    @Test
    @DisplayName("资料不存在时更新状态抛出业务异常")
    void updateMaterialStatus_shouldThrowWhenNotExist() {
        when(examMaterialMapper.selectById(7L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> examService.updateMaterialStatus(1L, 7L, "已办"));
        verify(examMaterialMapper, never()).updateById(any(ExamMaterial.class));
    }

    @Test
    @DisplayName("非资料归属人更新状态抛出业务异常")
    void updateMaterialStatus_shouldThrowWhenNotOwner() {
        when(examMaterialMapper.selectById(7L)).thenReturn(buildMaterial(7L, 2L, "待办"));

        assertThrows(BusinessException.class, () -> examService.updateMaterialStatus(1L, 7L, "已办"));
        verify(examMaterialMapper, never()).updateById(any(ExamMaterial.class));
    }

    @Test
    @DisplayName("资料状态更新成功后返回新状态")
    void updateMaterialStatus_shouldUpdateStatus() {
        when(examMaterialMapper.selectById(7L)).thenReturn(buildMaterial(7L, 1L, "待办"));
        when(examMaterialMapper.updateById(any(ExamMaterial.class))).thenReturn(1);

        ExamMaterialVO vo = examService.updateMaterialStatus(1L, 7L, "已办");

        assertEquals("已办", vo.getStatus());
        assertNotNull(vo.getName());
    }

    /**
     * 构造备考计划实体
     *
     * @param id       主键
     * @param userId   用户ID
     * @param done     打卡状态
     * @param planDate 计划日期
     * @return 备考计划实体
     */
    private ExamPlan buildPlan(Long id, Long userId, Integer done, LocalDate planDate) {
        ExamPlan plan = new ExamPlan();
        plan.setId(id);
        plan.setUserId(userId);
        plan.setSeq(1);
        plan.setPlanDate(planDate);
        plan.setStage("阶段1 基础筑基");
        plan.setSubject("科一");
        plan.setContent("【科一】职业理念·教育观");
        plan.setPlanHours(new BigDecimal("1.5"));
        plan.setDone(done);
        return plan;
    }

    /**
     * 构造背诵实体
     *
     * @param id        主键
     * @param userId    用户ID
     * @param seq       序号
     * @param mastery   掌握度
     * @param firstDate 首背日期
     * @return 背诵实体
     */
    private ExamRecall buildRecall(Long id, Long userId, Integer seq, String mastery, LocalDate firstDate) {
        ExamRecall recall = new ExamRecall();
        recall.setId(id);
        recall.setUserId(userId);
        recall.setSeq(seq);
        recall.setModule("教育基础");
        recall.setContent("教育的产生与发展");
        recall.setMastery(mastery);
        recall.setFirstDate(firstDate);
        return recall;
    }

    /**
     * 构造模考实体
     *
     * @param id     主键
     * @param userId 用户ID
     * @return 模考实体
     */
    private ExamMock buildMock(Long id, Long userId) {
        ExamMock mock = new ExamMock();
        mock.setId(id);
        mock.setUserId(userId);
        mock.setSeq(1);
        mock.setMockType("真题");
        mock.setPaper("2026 下半年真题");
        return mock;
    }

    /**
     * 构造资料实体
     *
     * @param id     主键
     * @param userId 用户ID
     * @param status 状态
     * @return 资料实体
     */
    private ExamMaterial buildMaterial(Long id, Long userId, String status) {
        ExamMaterial material = new ExamMaterial();
        material.setId(id);
        material.setUserId(userId);
        material.setSeq(1);
        material.setCategory("免费");
        material.setName("考试大纲");
        material.setStatus(status);
        return material;
    }

    /**
     * 构造打卡请求
     *
     * @param done 打卡状态
     * @return 打卡请求
     */
    private ExamPlanCheckRequest buildCheckRequest(Integer done) {
        ExamPlanCheckRequest request = new ExamPlanCheckRequest();
        request.setDone(done);
        return request;
    }

    /**
     * 构造背诵更新请求
     *
     * @param firstDate 首背日期
     * @return 背诵更新请求
     */
    private ExamRecallUpdateRequest buildRecallRequest(LocalDate firstDate) {
        ExamRecallUpdateRequest request = new ExamRecallUpdateRequest();
        request.setFirstDate(firstDate);
        return request;
    }
}