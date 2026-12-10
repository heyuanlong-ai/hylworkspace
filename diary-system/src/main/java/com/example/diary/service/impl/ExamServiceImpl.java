package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.common.ResultCode;
import com.example.diary.dto.request.ExamMockUpdateRequest;
import com.example.diary.dto.request.ExamPlanCheckRequest;
import com.example.diary.dto.request.ExamPlanQueryRequest;
import com.example.diary.dto.request.ExamRecallUpdateRequest;
import com.example.diary.dto.response.ExamMaterialVO;
import com.example.diary.dto.response.ExamMockVO;
import com.example.diary.dto.response.ExamOverviewVO;
import com.example.diary.dto.response.ExamPlanVO;
import com.example.diary.dto.response.ExamRecallVO;
import com.example.diary.entity.ExamMaterial;
import com.example.diary.entity.ExamMock;
import com.example.diary.entity.ExamPlan;
import com.example.diary.entity.ExamRecall;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.ExamMaterialMapper;
import com.example.diary.mapper.ExamMockMapper;
import com.example.diary.mapper.ExamPlanMapper;
import com.example.diary.mapper.ExamRecallMapper;
import com.example.diary.service.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 教资备考服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    /**
     * 笔试日期配置，格式 yyyy-MM-dd，默认 2027-03-13
     */
    @Value("${exam.date:2027-03-13}")
    private String examDateConfig;

    /**
     * 笔试日期回退值，配置缺失或格式错误时使用
     */
    private static final LocalDate DEFAULT_EXAM_DATE = LocalDate.of(2027, 3, 13);

    /**
     * 打卡状态：未开始
     */
    private static final int DONE_NONE = 0;

    /**
     * 默认分页大小（全周期仅 102 条，一次返回即可）
     */
    private static final long DEFAULT_SIZE = 200L;

    private final ExamPlanMapper examPlanMapper;

    private final ExamRecallMapper examRecallMapper;

    private final ExamMockMapper examMockMapper;

    private final ExamMaterialMapper examMaterialMapper;

    @Override
    public ExamOverviewVO getOverview(Long userId) {
        checkUserId(userId);

        ExamOverviewVO overview = examPlanMapper.selectPlanStats(userId);
        if (overview == null) {
            overview = new ExamOverviewVO();
        }
        int planDays = safeInt(overview.getPlanDays());
        int doneDays = safeInt(overview.getDoneDays());
        overview.setPlanDays(planDays);
        overview.setDoneDays(doneDays);
        overview.setMissDays(safeInt(overview.getMissDays()));
        overview.setTodoDays(safeInt(overview.getTodoDays()));
        overview.setSubject1Total(safeInt(overview.getSubject1Total()));
        overview.setSubject1Done(safeInt(overview.getSubject1Done()));
        overview.setSubject2Total(safeInt(overview.getSubject2Total()));
        overview.setSubject2Done(safeInt(overview.getSubject2Done()));
        overview.setReviewTotal(safeInt(overview.getReviewTotal()));
        overview.setReviewDone(safeInt(overview.getReviewDone()));
        overview.setPlanHours(safeDouble(overview.getPlanHours()));
        overview.setActualHours(safeDouble(overview.getActualHours()));
        // 完成率保留两位小数，计划为 0 时按 0 处理，避免除零
        overview.setRate(planDays > 0 ? Math.round(doneDays * 10000.0 / planDays) / 100.0 : 0.0);

        // 模考记录统计
        Long mockTotal = examMockMapper.selectCount(new LambdaQueryWrapper<ExamMock>()
                .eq(ExamMock::getUserId, userId));
        Long mockDone = examMockMapper.selectCount(new LambdaQueryWrapper<ExamMock>()
                .eq(ExamMock::getUserId, userId)
                .and(w -> w.isNotNull(ExamMock::getScore1).or().isNotNull(ExamMock::getScore2)));
        overview.setMockTotal(mockTotal == null ? 0 : mockTotal.intValue());
        overview.setMockDone(mockDone == null ? 0 : mockDone.intValue());

        // 背诵追踪统计
        List<ExamRecallVO> recalls = buildRecallList(userId);
        overview.setRecallTotal(recalls.size());
        overview.setRecallDone((int) recalls.stream()
                .filter(r -> r.getFirstDate() != null)
                .count());
        overview.setRecallDue((int) recalls.stream()
                .filter(r -> Boolean.TRUE.equals(r.getReviewDue()))
                .count());

        // 今天处于计划的第几天
        LocalDate today = LocalDate.now();
        List<ExamPlan> todayPlans = examPlanMapper.selectList(new LambdaQueryWrapper<ExamPlan>()
                .eq(ExamPlan::getUserId, userId)
                .eq(ExamPlan::getPlanDate, today));
        if (!todayPlans.isEmpty()) {
            overview.setTodaySeq(todayPlans.get(0).getSeq());
            overview.setTodayStage(todayPlans.get(0).getStage());
        }

        LocalDate examDate = resolveExamDate();
        overview.setExamDate(examDate);
        long daysLeft = ChronoUnit.DAYS.between(today, examDate);
        overview.setDaysLeft(daysLeft < 0 ? 0 : (int) daysLeft);

        return overview;
    }

    @Override
    public ExamPlanVO getDayPlan(Long userId, LocalDate date) {
        checkUserId(userId);
        LocalDate targetDate = date == null ? LocalDate.now() : date;

        List<ExamPlan> plans = examPlanMapper.selectList(new LambdaQueryWrapper<ExamPlan>()
                .eq(ExamPlan::getUserId, userId)
                .eq(ExamPlan::getPlanDate, targetDate));
        if (plans.isEmpty()) {
            return null;
        }
        return toPlanVO(plans.get(0));
    }

    @Override
    public List<ExamPlanVO> listDayPlans(Long userId, LocalDate date) {
        checkUserId(userId);
        LocalDate targetDate = date == null ? LocalDate.now() : date;

        List<ExamPlan> plans = examPlanMapper.selectList(new LambdaQueryWrapper<ExamPlan>()
                .eq(ExamPlan::getUserId, userId)
                .eq(ExamPlan::getPlanDate, targetDate)
                .orderByAsc(ExamPlan::getSeq));
        List<ExamPlanVO> list = new ArrayList<>(plans.size());
        for (ExamPlan plan : plans) {
            list.add(toPlanVO(plan));
        }
        return list;
    }

    @Override
    public PageResult<ExamPlanVO> pagePlan(Long userId, ExamPlanQueryRequest request) {
        checkUserId(userId);
        ExamPlanQueryRequest query = request == null ? new ExamPlanQueryRequest() : request;
        long current = query.getCurrent() == null || query.getCurrent() <= 0 ? 1L : query.getCurrent();
        long size = query.getSize() == null || query.getSize() <= 0 ? DEFAULT_SIZE : query.getSize();

        LambdaQueryWrapper<ExamPlan> wrapper = new LambdaQueryWrapper<ExamPlan>()
                .eq(ExamPlan::getUserId, userId)
                .eq(StrUtil.isNotBlank(query.getStage()), ExamPlan::getStage, query.getStage())
                .eq(StrUtil.isNotBlank(query.getSubject()), ExamPlan::getSubject, query.getSubject())
                .eq(query.getStatus() != null, ExamPlan::getDone, query.getStatus())
                .orderByAsc(ExamPlan::getSeq);

        IPage<ExamPlan> page = examPlanMapper.selectPage(new Page<>(current, size), wrapper);
        List<ExamPlanVO> records = new ArrayList<>(page.getRecords().size());
        for (ExamPlan plan : page.getRecords()) {
            records.add(toPlanVO(plan));
        }
        return PageResult.of(page.getTotal(), records, current, size);
    }

    @Override
    public ExamPlanVO checkPlan(Long userId, Long planId, ExamPlanCheckRequest request) {
        checkUserId(userId);
        if (planId == null || request == null || request.getDone() == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        ExamPlan plan = examPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "备考计划不存在");
        }
        if (!plan.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "无权操作该备考计划");
        }

        plan.setDone(request.getDone());
        if (request.getActualHours() != null) {
            plan.setActualHours(request.getActualHours());
        }
        if (request.getNote() != null) {
            plan.setNote(request.getNote());
        }
        int result = examPlanMapper.updateById(plan);
        if (result <= 0) {
            log.error("备考打卡失败，用户ID：{}，计划ID：{}", userId, planId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "打卡失败，请稍后重试");
        }

        log.info("备考打卡成功，用户ID：{}，第{}天，状态：{}", userId, plan.getSeq(), plan.getDone());
        return toPlanVO(plan);
    }

    @Override
    public List<ExamRecallVO> listRecall(Long userId, Boolean onlyDue) {
        checkUserId(userId);
        List<ExamRecallVO> list = buildRecallList(userId);
        if (Boolean.TRUE.equals(onlyDue)) {
            List<ExamRecallVO> dueList = new ArrayList<>();
            for (ExamRecallVO vo : list) {
                if (Boolean.TRUE.equals(vo.getReviewDue())) {
                    dueList.add(vo);
                }
            }
            return dueList;
        }
        return list;
    }

    @Override
    public ExamRecallVO updateRecall(Long userId, Long id, ExamRecallUpdateRequest request) {
        checkUserId(userId);
        if (id == null || request == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        ExamRecall recall = examRecallMapper.selectById(id);
        if (recall == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "背诵条目不存在");
        }
        if (!recall.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "无权操作该背诵条目");
        }

        if (request.getFirstDate() != null) {
            recall.setFirstDate(request.getFirstDate());
        }
        if (request.getReview2Date() != null) {
            recall.setReview2Date(request.getReview2Date());
        }
        if (request.getReview4Date() != null) {
            recall.setReview4Date(request.getReview4Date());
        }
        if (request.getReview7Date() != null) {
            recall.setReview7Date(request.getReview7Date());
        }
        if (request.getMastery() != null) {
            recall.setMastery(request.getMastery());
        }
        if (request.getNote() != null) {
            recall.setNote(request.getNote());
        }
        int result = examRecallMapper.updateById(recall);
        if (result <= 0) {
            log.error("更新背诵进度失败，用户ID：{}，背诵ID：{}", userId, id);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新失败，请稍后重试");
        }

        return toRecallVO(recall, LocalDate.now());
    }

    @Override
    public List<ExamMockVO> listMock(Long userId) {
        checkUserId(userId);
        List<ExamMock> mocks = examMockMapper.selectList(new LambdaQueryWrapper<ExamMock>()
                .eq(ExamMock::getUserId, userId)
                .orderByAsc(ExamMock::getSeq));
        List<ExamMockVO> list = new ArrayList<>(mocks.size());
        for (ExamMock mock : mocks) {
            ExamMockVO vo = new ExamMockVO();
            BeanUtils.copyProperties(mock, vo);
            list.add(vo);
        }
        return list;
    }

    @Override
    public ExamMockVO updateMock(Long userId, Long id, ExamMockUpdateRequest request) {
        checkUserId(userId);
        if (id == null || request == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        ExamMock mock = examMockMapper.selectById(id);
        if (mock == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "模考记录不存在");
        }
        if (!mock.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "无权操作该模考记录");
        }

        if (request.getExamDate() != null) {
            mock.setExamDate(request.getExamDate());
        }
        if (request.getScore1() != null) {
            mock.setScore1(request.getScore1());
        }
        if (request.getScore2() != null) {
            mock.setScore2(request.getScore2());
        }
        if (request.getHandwritten() != null) {
            mock.setHandwritten(request.getHandwritten());
        }
        if (request.getProblem() != null) {
            mock.setProblem(request.getProblem());
        }
        if (request.getNextAction() != null) {
            mock.setNextAction(request.getNextAction());
        }
        int result = examMockMapper.updateById(mock);
        if (result <= 0) {
            log.error("更新模考记录失败，用户ID：{}，模考ID：{}", userId, id);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新失败，请稍后重试");
        }

        ExamMockVO vo = new ExamMockVO();
        BeanUtils.copyProperties(mock, vo);
        return vo;
    }

    @Override
    public List<ExamMaterialVO> listMaterial(Long userId, String category) {
        checkUserId(userId);
        List<ExamMaterial> materials = examMaterialMapper.selectList(new LambdaQueryWrapper<ExamMaterial>()
                .eq(ExamMaterial::getUserId, userId)
                .eq(StrUtil.isNotBlank(category), ExamMaterial::getCategory, category)
                .orderByAsc(ExamMaterial::getSeq));
        List<ExamMaterialVO> list = new ArrayList<>(materials.size());
        for (ExamMaterial material : materials) {
            ExamMaterialVO vo = new ExamMaterialVO();
            BeanUtils.copyProperties(material, vo);
            list.add(vo);
        }
        return list;
    }

    @Override
    public ExamMaterialVO updateMaterialStatus(Long userId, Long id, String status) {
        checkUserId(userId);
        if (id == null || StrUtil.isBlank(status)) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        ExamMaterial material = examMaterialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "备考资料不存在");
        }
        if (!material.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "无权操作该备考资料");
        }

        material.setStatus(status);
        int result = examMaterialMapper.updateById(material);
        if (result <= 0) {
            log.error("更新资料状态失败，用户ID：{}，资料ID：{}", userId, id);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新失败，请稍后重试");
        }

        ExamMaterialVO vo = new ExamMaterialVO();
        BeanUtils.copyProperties(material, vo);
        return vo;
    }

    /**
     * 校验用户ID是否有效
     *
     * @param userId 用户ID
     */
    private void checkUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
    }

    /**
     * 实体转计划VO，并标注是否为补打卡
     *
     * @param plan 计划实体
     * @return 计划VO
     */
    private ExamPlanVO toPlanVO(ExamPlan plan) {
        ExamPlanVO vo = new ExamPlanVO();
        BeanUtils.copyProperties(plan, vo);
        boolean checked = plan.getDone() != null && plan.getDone() != DONE_NONE;
        vo.setMakeup(checked && plan.getPlanDate() != null && plan.getPlanDate().isBefore(LocalDate.now()));
        return vo;
    }

    /**
     * 查询并组装背诵列表（含下一次复习推算）
     *
     * @param userId 用户ID
     * @return 背诵VO列表（按待复习优先、掌握度C优先排序）
     */
    private List<ExamRecallVO> buildRecallList(Long userId) {
        List<ExamRecall> recalls = examRecallMapper.selectList(new LambdaQueryWrapper<ExamRecall>()
                .eq(ExamRecall::getUserId, userId)
                .orderByAsc(ExamRecall::getSeq));
        LocalDate today = LocalDate.now();
        List<ExamRecallVO> list = new ArrayList<>(recalls.size());
        for (ExamRecall recall : recalls) {
            list.add(toRecallVO(recall, today));
        }
        list.sort(Comparator
                .comparing((ExamRecallVO vo) -> Boolean.TRUE.equals(vo.getReviewDue()) ? 0 : 1)
                .thenComparing(vo -> "C".equals(vo.getMastery()) ? 0 : 1)
                .thenComparing(ExamRecallVO::getSeq));
        return list;
    }

    /**
     * 实体转背诵VO，按 1-2-4-7 天规则推算下一次复习
     *
     * @param recall 背诵实体
     * @param today  今天
     * @return 背诵VO
     */
    private ExamRecallVO toRecallVO(ExamRecall recall, LocalDate today) {
        ExamRecallVO vo = new ExamRecallVO();
        BeanUtils.copyProperties(recall, vo);

        LocalDate nextDate = null;
        String nextStage = null;
        if (recall.getFirstDate() == null) {
            nextStage = "待首背";
        } else if (recall.getReview2Date() == null) {
            nextDate = recall.getFirstDate().plusDays(2);
            nextStage = "第2天";
        } else if (recall.getReview4Date() == null) {
            nextDate = recall.getFirstDate().plusDays(4);
            nextStage = "第4天";
        } else if (recall.getReview7Date() == null) {
            nextDate = recall.getFirstDate().plusDays(7);
            nextStage = "第7天";
        } else {
            nextStage = "已完成";
        }

        vo.setNextReviewDate(nextDate);
        vo.setNextReviewStage(nextStage);
        vo.setFinished(nextDate == null && recall.getFirstDate() != null);
        vo.setReviewDue(nextDate != null && !nextDate.isAfter(today));
        return vo;
    }

    /**
     * 整型空值安全转换
     *
     * @param value 原值
     * @return 非空整型
     */
    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 浮点空值安全转换
     *
     * @param value 原值
     * @return 非空浮点
     */
    private double safeDouble(Double value) {
        return value == null ? 0.0 : value;
    }

    /**
     * 解析配置中的笔试日期，格式错误时回退默认值
     *
     * @return 笔试日期
     */
    private LocalDate resolveExamDate() {
        try {
            return LocalDate.parse(examDateConfig);
        } catch (Exception e) {
            log.warn("exam.date 配置格式不正确：{}，已回退默认日期 {}", examDateConfig, DEFAULT_EXAM_DATE);
            return DEFAULT_EXAM_DATE;
        }
    }
}