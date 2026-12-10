package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diary.common.PageResult;
import com.example.diary.common.ResultCode;
import com.example.diary.dto.request.DiaryAddRequest;
import com.example.diary.dto.request.DiaryPageRequest;
import com.example.diary.dto.request.DiaryUpdateRequest;
import com.example.diary.dto.response.DiaryStatsVO;
import com.example.diary.dto.response.DiaryVO;
import com.example.diary.dto.response.MonthStatVO;
import com.example.diary.dto.response.SubjectStatVO;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.dto.response.TagStatVO;
import com.example.diary.entity.Diary;
import com.example.diary.entity.Task;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.DiaryMapper;
import com.example.diary.mapper.TaskMapper;
import com.example.diary.service.DiaryService;
import com.example.diary.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 日记服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryServiceImpl implements DiaryService {

    /**
     * 日期格式化器
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DiaryMapper diaryMapper;

    private final TaskMapper taskMapper;

    private final SubjectService subjectService;

    /**
     * 新增日记
     *
     * @param userId  用户ID
     * @param request 新增日记请求
     * @return 日记ID
     */
    @Override
    public Long addDiary(Long userId, DiaryAddRequest request) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 构建日记对象
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(request.getTitle());
        diary.setContent(request.getContent());
        diary.setMood(request.getMood());
        diary.setWeather(request.getWeather());
        diary.setWorkDone(request.getWorkDone());
        diary.setPlanNext(request.getPlanNext());
        diary.setHours(request.getHours());
        diary.setTags(request.getTags());
        diary.setIsTop(request.getIsTop() != null ? request.getIsTop() : 0);
        diary.setLogDate(request.getLogDate() != null ? request.getLogDate() : LocalDate.now());
        diary.setSubjectId(request.getSubjectId());
        diary.setStudyMinutes(request.getStudyMinutes());

        // 插入日记
        int result = diaryMapper.insert(diary);
        if (result <= 0) {
            log.error("新增日记失败，用户ID：{}", userId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "新增日记失败，请稍后重试");
        }

        log.info("新增日记成功，用户ID：{}，日记ID：{}", userId, diary.getId());
        return diary.getId();
    }

    /**
     * 更新日记
     *
     * @param userId  用户ID
     * @param request 更新日记请求
     */
    @Override
    public void updateDiary(Long userId, DiaryUpdateRequest request) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null || request.getId() == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 查询日记是否存在且属于当前用户
        Diary diary = getDiaryAndCheckPermission(userId, request.getId());

        // 更新日记内容
        diary.setTitle(request.getTitle());
        diary.setContent(request.getContent());
        diary.setMood(request.getMood());
        diary.setWeather(request.getWeather());
        diary.setWorkDone(request.getWorkDone());
        diary.setPlanNext(request.getPlanNext());
        diary.setHours(request.getHours());
        diary.setTags(request.getTags());
        if (request.getIsTop() != null) {
            diary.setIsTop(request.getIsTop());
        }
        if (request.getLogDate() != null) {
            diary.setLogDate(request.getLogDate());
        }
        diary.setSubjectId(request.getSubjectId());
        diary.setStudyMinutes(request.getStudyMinutes());

        // 执行更新
        int result = diaryMapper.updateById(diary);
        if (result <= 0) {
            log.error("更新日记失败，日记ID：{}", request.getId());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新日记失败，请稍后重试");
        }

        log.info("更新日记成功，用户ID：{}，日记ID：{}", userId, request.getId());
    }

    /**
     * 删除日记
     *
     * @param userId  用户ID
     * @param diaryId 日记ID
     */
    @Override
    public void deleteDiary(Long userId, Long diaryId) {
        // 参数校验
        if (userId == null || userId <= 0 || diaryId == null || diaryId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 查询日记是否存在且属于当前用户
        getDiaryAndCheckPermission(userId, diaryId);

        // 逻辑删除
        int result = diaryMapper.deleteById(diaryId);
        if (result <= 0) {
            log.error("删除日记失败，日记ID：{}", diaryId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "删除日记失败，请稍后重试");
        }

        log.info("删除日记成功，用户ID：{}，日记ID：{}", userId, diaryId);
    }

    /**
     * 根据ID获取日记详情
     *
     * @param userId  用户ID
     * @param diaryId 日记ID
     * @return 日记详情
     */
    @Override
    public DiaryVO getDiaryDetail(Long userId, Long diaryId) {
        // 参数校验
        if (userId == null || userId <= 0 || diaryId == null || diaryId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 查询日记并校验权限
        Diary diary = getDiaryAndCheckPermission(userId, diaryId);

        // 转换为VO
        return convertToVO(diary);
    }

    /**
     * 分页查询日记列表
     *
     * @param userId  用户ID
     * @param request 分页查询请求
     * @return 分页结果
     */
    @Override
    public PageResult<DiaryVO> pageDiary(Long userId, DiaryPageRequest request) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        // 请求为空时使用默认参数，保持变量只赋值一次以便 lambda 引用
        DiaryPageRequest finalRequest = request == null ? new DiaryPageRequest() : request;

        // 分页参数处理，设置默认值和边界值
        long current = finalRequest.getCurrent() != null && finalRequest.getCurrent() > 0 ? finalRequest.getCurrent() : 1L;
        long size = finalRequest.getSize() != null && finalRequest.getSize() > 0 ? finalRequest.getSize() : 10L;
        // 限制每页最大条数，防止恶意查询
        if (size > 100) {
            size = 100;
        }

        // 构建查询条件
        LambdaQueryWrapper<Diary> queryWrapper = new LambdaQueryWrapper<>();
        // 只查询当前用户的日记
        queryWrapper.eq(Diary::getUserId, userId);

        // 关键词搜索（标题、内容或今日工作模糊匹配）
        if (StrUtil.isNotBlank(finalRequest.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Diary::getTitle, finalRequest.getKeyword())
                    .or()
                    .like(Diary::getContent, finalRequest.getKeyword())
                    .or()
                    .like(Diary::getWorkDone, finalRequest.getKeyword()));
        }

        // 标签筛选（多标签按逗号分隔，任一命中即可）
        if (StrUtil.isNotBlank(finalRequest.getTags())) {
            queryWrapper.like(Diary::getTags, finalRequest.getTags().trim());
        }

        // 心情标签筛选
        if (finalRequest.getMood() != null && finalRequest.getMood() > 0) {
            queryWrapper.eq(Diary::getMood, finalRequest.getMood());
        }

        // 学科筛选
        if (finalRequest.getSubjectId() != null && finalRequest.getSubjectId() > 0) {
            queryWrapper.eq(Diary::getSubjectId, finalRequest.getSubjectId());
        }

        // 日期范围筛选
        if (StrUtil.isNotBlank(finalRequest.getStartDate())) {
            try {
                LocalDate startDate = LocalDate.parse(finalRequest.getStartDate(), DATE_FORMATTER);
                LocalDateTime startDateTime = LocalDateTime.of(startDate, LocalTime.MIN);
                queryWrapper.ge(Diary::getCreateTime, startDateTime);
            } catch (Exception e) {
                log.warn("开始日期格式错误，startDate：{}", finalRequest.getStartDate());
            }
        }
        if (StrUtil.isNotBlank(finalRequest.getEndDate())) {
            try {
                LocalDate endDate = LocalDate.parse(finalRequest.getEndDate(), DATE_FORMATTER);
                LocalDateTime endDateTime = LocalDateTime.of(endDate, LocalTime.MAX);
                queryWrapper.le(Diary::getCreateTime, endDateTime);
            } catch (Exception e) {
                log.warn("结束日期格式错误，endDate：{}", finalRequest.getEndDate());
            }
        }

        // 排序：置顶优先，然后按创建时间倒序
        queryWrapper.orderByDesc(Diary::getIsTop)
                .orderByDesc(Diary::getCreateTime);

        // 执行分页查询
        IPage<Diary> page = new Page<>(current, size);
        IPage<Diary> diaryPage = diaryMapper.selectPage(page, queryWrapper);

        // 转换为VO列表
        List<DiaryVO> voList = new ArrayList<>();
        if (diaryPage.getRecords() != null && !diaryPage.getRecords().isEmpty()) {
            voList = diaryPage.getRecords().stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        }

        // 构建分页结果
        return PageResult.of(diaryPage.getTotal(), voList, current, size);
    }

    @Override
    public List<DiaryVO> getTodayDiaries(Long userId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }

        // 计算今天的时间范围：[今天00:00:00, 今天23:59:59.999999999]
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(today, LocalTime.MAX);

        LambdaQueryWrapper<Diary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Diary::getUserId, userId)
                .ge(Diary::getCreateTime, startTime)
                .le(Diary::getCreateTime, endTime)
                .orderByDesc(Diary::getIsTop)
                .orderByDesc(Diary::getCreateTime);

        List<Diary> diaries = diaryMapper.selectList(queryWrapper);
        if (diaries == null || diaries.isEmpty()) {
            return new ArrayList<>();
        }
        return diaries.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public DiaryStatsVO getDiaryStats(Long userId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }

        DiaryStatsVO statsVO = new DiaryStatsVO();

        // 1. 统计总数与累计工时
        Map<String, Object> summary = diaryMapper.selectSummaryByUser(userId);
        statsVO.setTotalCount(getLongValue(summary, "totalCount"));
        statsVO.setTotalHours(getBigDecimalValue(summary, "totalHours"));

        // 2. 按月统计
        List<Map<String, Object>> monthRows = diaryMapper.selectMonthStatsByUser(userId);
        List<MonthStatVO> monthStats = new ArrayList<>();
        if (monthRows != null) {
            for (Map<String, Object> row : monthRows) {
                MonthStatVO monthStat = new MonthStatVO();
                monthStat.setMonth(getStringValue(row, "month"));
                monthStat.setCount(getLongValue(row, "count"));
                monthStat.setHours(getBigDecimalValue(row, "hours"));
                monthStats.add(monthStat);
            }
        }
        statsVO.setMonthStats(monthStats);

        // 3. 标签统计：只查询标签列，在内存中按逗号拆分后计数
        LambdaQueryWrapper<Diary> tagsWrapper = new LambdaQueryWrapper<>();
        tagsWrapper.select(Diary::getTags)
                .eq(Diary::getUserId, userId)
                .isNotNull(Diary::getTags)
                .ne(Diary::getTags, "");
        List<Diary> tagDiaries = diaryMapper.selectList(tagsWrapper);
        statsVO.setTagStats(countTags(tagDiaries));

        // 4. 学习时长统计：今日、本周、累计
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1L);
        statsVO.setTodayStudyMinutes(toLong(diaryMapper.selectStudyMinutesBetween(
                userId, today.format(DATE_FORMATTER), today.format(DATE_FORMATTER))));
        statsVO.setWeekStudyMinutes(toLong(diaryMapper.selectStudyMinutesBetween(
                userId, weekStart.format(DATE_FORMATTER), today.format(DATE_FORMATTER))));
        statsVO.setTotalStudyMinutes(toLong(diaryMapper.selectTotalStudyMinutes(userId)));

        // 5. 学科学习统计
        statsVO.setSubjectStats(buildSubjectStats(userId));

        // 6. 今日任务完成情况与累计星星
        statsVO.setTodayTaskTotal(countTodayTask(userId, null));
        statsVO.setTodayTaskDone(countTodayTask(userId, 1));
        statsVO.setStarCount(toLong(taskMapper.selectStarCountByUser(userId)));

        // 7. 连续打卡天数
        statsVO.setStreakDays(calcStreakDays(diaryMapper.selectLogDatesByUser(userId)));

        return statsVO;
    }

    /**
     * 构建学科学习统计（学科名称与颜色从学科服务补全）
     *
     * @param userId 用户ID
     * @return 学科统计列表
     */
    private List<SubjectStatVO> buildSubjectStats(Long userId) {
        List<Map<String, Object>> rows = diaryMapper.selectSubjectStatsByUser(userId);
        List<SubjectStatVO> result = new ArrayList<>();
        if (rows == null || rows.isEmpty()) {
            return result;
        }
        List<SubjectVO> subjects = subjectService.listAll();
        Map<Long, SubjectVO> subjectMap = new HashMap<>();
        if (subjects != null) {
            for (SubjectVO subject : subjects) {
                subjectMap.put(subject.getId(), subject);
            }
        }
        for (Map<String, Object> row : rows) {
            SubjectStatVO stat = new SubjectStatVO();
            Long subjectId = getLongValue(row, "subjectId");
            stat.setSubjectId(subjectId);
            stat.setMinutes(getLongValue(row, "minutes"));
            stat.setCount(getLongValue(row, "count"));
            SubjectVO subject = subjectMap.get(subjectId);
            if (subject != null) {
                stat.setSubjectName(subject.getName());
                stat.setSubjectColor(subject.getColor());
            }
            result.add(stat);
        }
        return result;
    }

    /**
     * 统计今日任务数量
     *
     * @param userId 用户ID
     * @param status 状态，null 表示全部
     * @return 任务数量
     */
    private Long countTodayTask(Long userId, Integer status) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getUserId, userId)
                .eq(Task::getDueDate, LocalDate.now());
        if (status != null) {
            wrapper.eq(Task::getStatus, status);
        }
        Long count = taskMapper.selectCount(wrapper);
        return count == null ? 0L : count;
    }

    /**
     * 计算连续打卡天数（从今天或昨天开始向前连续计算）
     *
     * @param logDates 有学习记录的日期列表，格式 yyyy-MM-dd，已倒序
     * @return 连续天数
     */
    private Long calcStreakDays(List<String> logDates) {
        if (logDates == null || logDates.isEmpty()) {
            return 0L;
        }
        Set<LocalDate> dateSet = new HashSet<>();
        for (String logDate : logDates) {
            try {
                dateSet.add(LocalDate.parse(logDate, DATE_FORMATTER));
            } catch (Exception e) {
                log.warn("打卡日期格式错误，日期：{}", logDate);
            }
        }
        if (dateSet.isEmpty()) {
            return 0L;
        }
        // 今天有记录从今天算起，否则从昨天算起（允许今天还没写）
        LocalDate cursor = LocalDate.now();
        if (!dateSet.contains(cursor)) {
            cursor = cursor.minusDays(1);
            if (!dateSet.contains(cursor)) {
                return 0L;
            }
        }
        long days = 0;
        while (dateSet.contains(cursor)) {
            days++;
            cursor = cursor.minusDays(1);
        }
        return days;
    }

    /**
     * 将可能为 null 的 Long 值安全转换
     *
     * @param value 原始值
     * @return 非空 Long，null 转为 0
     */
    private Long toLong(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 统计标签出现次数
     *
     * @param diaries 日记列表（仅标签字段有效）
     * @return 标签统计列表，按次数倒序
     */
    private List<TagStatVO> countTags(List<Diary> diaries) {
        if (diaries == null || diaries.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Long> tagCountMap = new LinkedHashMap<>();
        for (Diary diary : diaries) {
            if (StrUtil.isBlank(diary.getTags())) {
                continue;
            }
            for (String tag : diary.getTags().split(",")) {
                String trimmedTag = tag.trim();
                if (StrUtil.isNotBlank(trimmedTag)) {
                    tagCountMap.merge(trimmedTag, 1L, Long::sum);
                }
            }
        }

        return tagCountMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> new TagStatVO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * 从统计结果中安全读取 Long 值
     *
     * @param map 统计结果
     * @param key 字段名
     * @return 字段值，不存在时返回0
     */
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map == null ? null : map.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        return 0L;
    }

    /**
     * 从统计结果中安全读取 BigDecimal 值
     *
     * @param map 统计结果
     * @param key 字段名
     * @return 字段值，不存在时返回0
     */
    private BigDecimal getBigDecimalValue(Map<String, Object> map, String key) {
        Object value = map == null ? null : map.get(key);
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return BigDecimal.ZERO;
    }

    /**
     * 从统计结果中安全读取 String 值
     *
     * @param map 统计结果
     * @param key 字段名
     * @return 字段值，不存在时返回null
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map == null ? null : map.get(key);
        return value == null ? null : value.toString();
    }

    /**
     * 查询日记并校验权限（日记必须存在且属于当前用户）
     *
     * @param userId  用户ID
     * @param diaryId 日记ID
     * @return 日记实体
     */
    private Diary getDiaryAndCheckPermission(Long userId, Long diaryId) {
        Diary diary = diaryMapper.selectById(diaryId);
        if (diary == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "日记不存在");
        }
        // 校验日记所属用户，防止越权访问
        if (!diary.getUserId().equals(userId)) {
            log.warn("用户尝试访问他人日记，用户ID：{}，日记ID：{}，日记所属用户ID：{}",
                    userId, diaryId, diary.getUserId());
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "日记不存在");
        }
        return diary;
    }

    /**
     * 将日记实体转换为视图对象
     *
     * @param diary 日记实体
     * @return 日记视图对象
     */
    private DiaryVO convertToVO(Diary diary) {
        if (diary == null) {
            return null;
        }
        DiaryVO vo = new DiaryVO();
        BeanUtils.copyProperties(diary, vo);
        return vo;
    }
}