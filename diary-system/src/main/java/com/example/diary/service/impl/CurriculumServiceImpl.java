package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.diary.common.ResultCode;
import com.example.diary.dto.request.OralCalcSubmitRequest;
import com.example.diary.dto.request.StudyProgressUpdateRequest;
import com.example.diary.dto.response.CurriculumTreeVO;
import com.example.diary.dto.response.LessonVO;
import com.example.diary.dto.response.OralCalcRecordVO;
import com.example.diary.dto.response.OralCalcStatsVO;
import com.example.diary.dto.response.OralCalcVO;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.dto.response.TextbookVO;
import com.example.diary.dto.response.UnitVO;
import com.example.diary.dto.response.WrongQuestionVO;
import com.example.diary.entity.OralCalc;
import com.example.diary.entity.OralCalcRecord;
import com.example.diary.entity.StudyProgress;
import com.example.diary.entity.Textbook;
import com.example.diary.entity.TextbookLesson;
import com.example.diary.entity.TextbookUnit;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.OralCalcMapper;
import com.example.diary.mapper.OralCalcRecordMapper;
import com.example.diary.mapper.StudyProgressMapper;
import com.example.diary.mapper.TextbookLessonMapper;
import com.example.diary.mapper.TextbookMapper;
import com.example.diary.mapper.TextbookUnitMapper;
import com.example.diary.service.CurriculumService;
import com.example.diary.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 教材学习服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CurriculumServiceImpl implements CurriculumService {

    /**
     * 学习状态：已学
     */
    private static final int STATUS_STUDIED = 2;

    /**
     * 学习状态：已掌握
     */
    private static final int STATUS_MASTERED = 3;

    /**
     * 默认口算取题数量
     */
    private static final int DEFAULT_CALC_LIMIT = 10;

    /**
     * 单次口算取题上限
     */
    private static final int MAX_CALC_LIMIT = 50;

    /**
     * 最近练习记录展示条数
     */
    private static final int RECENT_RECORD_SIZE = 5;

    /**
     * 错题本默认返回条数
     */
    private static final int DEFAULT_WRONG_LIMIT = 20;

    /**
     * 错题本返回条数上限
     */
    private static final int MAX_WRONG_LIMIT = 100;

    /**
     * 错题本扫描的最近练习记录条数
     */
    private static final int WRONG_SCAN_RECORD_SIZE = 30;

    private final TextbookMapper textbookMapper;

    private final TextbookUnitMapper textbookUnitMapper;

    private final TextbookLessonMapper textbookLessonMapper;

    private final StudyProgressMapper studyProgressMapper;

    private final OralCalcMapper oralCalcMapper;

    private final OralCalcRecordMapper oralCalcRecordMapper;

    private final SubjectService subjectService;

    @Override
    public List<TextbookVO> listTextbooks(Long userId, String grade, String semester) {
        LambdaQueryWrapper<Textbook> wrapper = new LambdaQueryWrapper<Textbook>()
                .eq(StrUtil.isNotBlank(grade), Textbook::getGrade, grade)
                .eq(StrUtil.isNotBlank(semester), Textbook::getSemester, semester)
                .orderByAsc(Textbook::getSort);
        List<Textbook> textbooks = textbookMapper.selectList(wrapper);
        if (textbooks == null || textbooks.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, SubjectVO> subjectMap = buildSubjectMap();
        List<TextbookVO> voList = new ArrayList<>(textbooks.size());
        for (Textbook textbook : textbooks) {
            TextbookVO vo = convertToVO(textbook, subjectMap);
            vo.setLessonTotal(countLessons(textbook.getId()));
            vo.setLessonDone(countDoneLessons(userId, textbook.getId()));
            vo.setRate(calcRate(vo.getLessonDone(), vo.getLessonTotal()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public CurriculumTreeVO getTree(Long userId, Long textbookId) {
        if (textbookId == null || textbookId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "教材ID无效");
        }
        Textbook textbook = textbookMapper.selectById(textbookId);
        if (textbook == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "教材不存在");
        }

        Map<Long, SubjectVO> subjectMap = buildSubjectMap();
        TextbookVO textbookVO = convertToVO(textbook, subjectMap);

        List<TextbookUnit> units = textbookUnitMapper.selectList(new LambdaQueryWrapper<TextbookUnit>()
                .eq(TextbookUnit::getTextbookId, textbookId)
                .orderByAsc(TextbookUnit::getSort));
        if (units == null || units.isEmpty()) {
            textbookVO.setLessonTotal(0);
            textbookVO.setLessonDone(0);
            textbookVO.setRate(0.0);
            CurriculumTreeVO emptyTree = new CurriculumTreeVO();
            emptyTree.setTextbook(textbookVO);
            emptyTree.setUnits(new ArrayList<>());
            return emptyTree;
        }

        List<TextbookLesson> allLessons = textbookLessonMapper.selectList(
                new LambdaQueryWrapper<TextbookLesson>()
                        .in(TextbookLesson::getUnitId,
                                units.stream().map(TextbookUnit::getId).collect(Collectors.toList()))
                        .orderByAsc(TextbookLesson::getSort));
        if (allLessons == null) {
            allLessons = new ArrayList<>();
        }

        Map<Long, StudyProgress> progressMap = loadProgressMap(userId, allLessons);
        Map<Long, List<TextbookLesson>> lessonByUnit = allLessons.stream()
                .collect(Collectors.groupingBy(TextbookLesson::getUnitId));

        int lessonTotal = allLessons.size();
        int lessonDone = 0;
        List<UnitVO> unitVOList = new ArrayList<>(units.size());
        for (TextbookUnit unit : units) {
            UnitVO unitVO = new UnitVO();
            unitVO.setId(unit.getId());
            unitVO.setTextbookId(unit.getTextbookId());
            unitVO.setUnitNo(unit.getUnitNo());
            unitVO.setTitle(unit.getTitle());
            unitVO.setTheme(unit.getTheme());
            unitVO.setObjectives(unit.getObjectives());

            List<TextbookLesson> unitLessons = lessonByUnit.getOrDefault(unit.getId(), new ArrayList<>());
            List<LessonVO> lessonVOList = new ArrayList<>(unitLessons.size());
            int unitDone = 0;
            for (TextbookLesson lesson : unitLessons) {
                LessonVO lessonVO = convertLesson(lesson, progressMap.get(lesson.getId()));
                if (isFinished(lessonVO.getStatus())) {
                    unitDone++;
                }
                lessonVOList.add(lessonVO);
            }
            unitVO.setLessons(lessonVOList);
            unitVO.setLessonTotal(unitLessons.size());
            unitVO.setLessonDone(unitDone);
            lessonDone += unitDone;
            unitVOList.add(unitVO);
        }

        textbookVO.setLessonTotal(lessonTotal);
        textbookVO.setLessonDone(lessonDone);
        textbookVO.setRate(calcRate(lessonDone, lessonTotal));

        CurriculumTreeVO tree = new CurriculumTreeVO();
        tree.setTextbook(textbookVO);
        tree.setUnits(unitVOList);
        return tree;
    }

    @Override
    public List<LessonVO> listLessons(Long userId, Long unitId) {
        if (unitId == null || unitId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "单元ID无效");
        }
        List<TextbookLesson> lessons = textbookLessonMapper.selectList(
                new LambdaQueryWrapper<TextbookLesson>()
                        .eq(TextbookLesson::getUnitId, unitId)
                        .orderByAsc(TextbookLesson::getSort));
        if (lessons == null || lessons.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, StudyProgress> progressMap = loadProgressMap(userId, lessons);
        return lessons.stream()
                .map(lesson -> convertLesson(lesson, progressMap.get(lesson.getId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LessonVO updateProgress(Long userId, Long operatorId, StudyProgressUpdateRequest request) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null || request.getLessonId() == null || request.getLessonId() <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "课时ID无效");
        }

        TextbookLesson lesson = textbookLessonMapper.selectById(request.getLessonId());
        if (lesson == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "课时不存在");
        }
        TextbookUnit unit = textbookUnitMapper.selectById(lesson.getUnitId());
        if (unit == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "课时所属单元不存在");
        }

        StudyProgress progress = studyProgressMapper.selectOne(new LambdaQueryWrapper<StudyProgress>()
                .eq(StudyProgress::getUserId, userId)
                .eq(StudyProgress::getLessonId, lesson.getId()));
        boolean insert = false;
        if (progress == null) {
            progress = new StudyProgress();
            progress.setUserId(userId);
            progress.setTextbookId(unit.getTextbookId());
            progress.setUnitId(unit.getId());
            progress.setLessonId(lesson.getId());
            progress.setStatus(0);
            progress.setStudyMinutes(0);
            insert = true;
        }

        if (request.getStatus() != null) {
            progress.setStatus(request.getStatus());
        }
        if (StrUtil.isNotBlank(request.getMastery())) {
            progress.setMastery(request.getMastery().trim().toUpperCase());
        }
        if (request.getStudyMinutes() != null && request.getStudyMinutes() > 0) {
            int current = progress.getStudyMinutes() == null ? 0 : progress.getStudyMinutes();
            progress.setStudyMinutes(current + request.getStudyMinutes());
        }
        if (StrUtil.isNotBlank(request.getNote())) {
            progress.setNote(request.getNote().trim());
        }
        progress.setLastStudyDate(LocalDate.now());
        progress.setOperatorId(operatorId);

        int result = insert ? studyProgressMapper.insert(progress) : studyProgressMapper.updateById(progress);
        if (result <= 0) {
            log.error("更新学习进度失败，用户ID：{}，课时ID：{}", userId, request.getLessonId());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "更新学习进度失败，请稍后重试");
        }

        log.info("更新学习进度成功，学生ID：{}，操作人ID：{}，课时ID：{}，状态：{}",
                userId, operatorId, lesson.getId(), progress.getStatus());
        return convertLesson(lesson, progress);
    }

    @Override
    public List<OralCalcVO> listOralCalc(Long textbookId, Long unitId, Integer limit) {
        if (textbookId == null || textbookId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "教材ID无效");
        }
        int size = limit == null || limit <= 0 ? DEFAULT_CALC_LIMIT : limit;
        if (size > MAX_CALC_LIMIT) {
            size = MAX_CALC_LIMIT;
        }

        LambdaQueryWrapper<OralCalc> wrapper = new LambdaQueryWrapper<OralCalc>()
                .eq(OralCalc::getTextbookId, textbookId)
                .eq(unitId != null && unitId > 0, OralCalc::getUnitId, unitId)
                .orderByAsc(OralCalc::getSort)
                .last("LIMIT " + size);
        List<OralCalc> calcs = oralCalcMapper.selectList(wrapper);
        if (calcs == null || calcs.isEmpty()) {
            return new ArrayList<>();
        }
        List<OralCalcVO> voList = new ArrayList<>(calcs.size());
        for (OralCalc calc : calcs) {
            OralCalcVO vo = new OralCalcVO();
            BeanUtils.copyProperties(calc, vo);
            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OralCalcRecordVO submitOralCalc(Long userId, Long operatorId, OralCalcSubmitRequest request) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        if (request == null || request.getTotal() == null || request.getTotal() <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "总题数无效");
        }
        int correct = request.getCorrect() == null ? 0 : request.getCorrect();
        if (correct > request.getTotal()) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "正确题数不能大于总题数");
        }

        OralCalcRecord record = new OralCalcRecord();
        record.setUserId(userId);
        record.setTextbookId(request.getTextbookId());
        record.setUnitId(request.getUnitId());
        record.setLessonId(request.getLessonId());
        record.setTotal(request.getTotal());
        record.setCorrect(correct);
        record.setDurationSeconds(request.getDurationSeconds() == null ? 0 : request.getDurationSeconds());
        record.setWrongList(StrUtil.isBlank(request.getWrongList()) ? null : request.getWrongList().trim());
        record.setPracticeDate(LocalDate.now());
        record.setOperatorId(operatorId);

        int result = oralCalcRecordMapper.insert(record);
        if (result <= 0) {
            log.error("保存口算练习记录失败，用户ID：{}", userId);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "保存口算记录失败，请稍后重试");
        }

        log.info("保存口算练习记录成功，学生ID：{}，操作人ID：{}，正确 {}/{}",
                userId, operatorId, correct, request.getTotal());
        return convertRecord(record);
    }

    @Override
    public OralCalcStatsVO getOralCalcStats(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }

        OralCalcStatsVO stats = new OralCalcStatsVO();
        OralCalcRecord summary = oralCalcRecordMapper.selectSummary(userId);
        int total = summary == null || summary.getTotal() == null ? 0 : summary.getTotal();
        int correct = summary == null || summary.getCorrect() == null ? 0 : summary.getCorrect();
        stats.setTotal(total);
        stats.setCorrect(correct);
        stats.setAccuracy(total > 0 ? Math.round(correct * 10000.0 / total) / 100.0 : 0.0);

        LocalDate today = LocalDate.now();
        List<OralCalcRecord> todayRecords = oralCalcRecordMapper.selectList(
                new LambdaQueryWrapper<OralCalcRecord>()
                        .eq(OralCalcRecord::getUserId, userId)
                        .eq(OralCalcRecord::getPracticeDate, today));
        int todayTotal = 0;
        int todayCorrect = 0;
        if (todayRecords != null) {
            for (OralCalcRecord record : todayRecords) {
                todayTotal += record.getTotal() == null ? 0 : record.getTotal();
                todayCorrect += record.getCorrect() == null ? 0 : record.getCorrect();
            }
        }
        stats.setTodayTotal(todayTotal);
        stats.setTodayCorrect(todayCorrect);

        List<OralCalcRecord> recent = oralCalcRecordMapper.selectList(
                new LambdaQueryWrapper<OralCalcRecord>()
                        .eq(OralCalcRecord::getUserId, userId)
                        .orderByDesc(OralCalcRecord::getPracticeDate)
                        .orderByDesc(OralCalcRecord::getId)
                        .last("LIMIT " + RECENT_RECORD_SIZE));
        List<OralCalcRecordVO> recentVO = new ArrayList<>();
        if (recent != null) {
            for (OralCalcRecord record : recent) {
                recentVO.add(convertRecord(record));
            }
        }
        stats.setRecentRecords(recentVO);
        return stats;
    }

    @Override
    public List<WrongQuestionVO> listWrongQuestions(Long userId, Integer limit) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "用户ID无效");
        }
        int size = limit == null || limit <= 0 ? DEFAULT_WRONG_LIMIT : Math.min(limit, MAX_WRONG_LIMIT);

        List<OralCalcRecord> records = oralCalcRecordMapper.selectList(
                new LambdaQueryWrapper<OralCalcRecord>()
                        .eq(OralCalcRecord::getUserId, userId)
                        .isNotNull(OralCalcRecord::getWrongList)
                        .orderByDesc(OralCalcRecord::getPracticeDate)
                        .orderByDesc(OralCalcRecord::getId)
                        .last("LIMIT " + WRONG_SCAN_RECORD_SIZE));
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, WrongQuestionVO> wrongMap = new LinkedHashMap<>();
        Set<Long> textbookIds = new HashSet<>();
        for (OralCalcRecord record : records) {
            if (StrUtil.isBlank(record.getWrongList())) {
                continue;
            }
            if (record.getTextbookId() != null) {
                textbookIds.add(record.getTextbookId());
            }
            for (String item : record.getWrongList().split(",")) {
                String expression = item == null ? "" : item.trim();
                if (StrUtil.isBlank(expression)) {
                    continue;
                }
                WrongQuestionVO vo = wrongMap.get(expression);
                if (vo == null) {
                    vo = new WrongQuestionVO();
                    vo.setExpression(expression);
                    vo.setWrongCount(1);
                    vo.setLastPracticeDate(record.getPracticeDate());
                    wrongMap.put(expression, vo);
                } else {
                    vo.setWrongCount(vo.getWrongCount() + 1);
                }
            }
        }
        if (wrongMap.isEmpty()) {
            return new ArrayList<>();
        }

        if (!textbookIds.isEmpty()) {
            List<OralCalc> calcs = oralCalcMapper.selectList(new LambdaQueryWrapper<OralCalc>()
                    .in(OralCalc::getTextbookId, textbookIds)
                    .in(OralCalc::getExpression, wrongMap.keySet()));
            if (calcs != null) {
                for (OralCalc calc : calcs) {
                    WrongQuestionVO vo = wrongMap.get(calc.getExpression());
                    if (vo != null) {
                        vo.setAnswer(calc.getAnswer());
                        vo.setDifficulty(calc.getDifficulty());
                    }
                }
            }
        }

        List<WrongQuestionVO> result = new ArrayList<>(wrongMap.values());
        result.sort(Comparator.comparing(WrongQuestionVO::getWrongCount).reversed());
        return result.size() > size ? new ArrayList<>(result.subList(0, size)) : result;
    }

    /**
     * 统计某教材的课时总数
     *
     * @param textbookId 教材ID
     * @return 课时总数
     */
    private int countLessons(Long textbookId) {
        List<TextbookUnit> units = textbookUnitMapper.selectList(new LambdaQueryWrapper<TextbookUnit>()
                .eq(TextbookUnit::getTextbookId, textbookId));
        if (units == null || units.isEmpty()) {
            return 0;
        }
        Long count = textbookLessonMapper.selectCount(new LambdaQueryWrapper<TextbookLesson>()
                .in(TextbookLesson::getUnitId, units.stream().map(TextbookUnit::getId).collect(Collectors.toList())));
        return count == null ? 0 : count.intValue();
    }

    /**
     * 统计某学生某教材已完成课时数
     *
     * @param userId     学生用户ID
     * @param textbookId 教材ID
     * @return 已完成课时数
     */
    private int countDoneLessons(Long userId, Long textbookId) {
        Integer count = studyProgressMapper.countFinishedLessons(userId, textbookId);
        return count == null ? 0 : count;
    }

    /**
     * 批量加载课时学习进度
     *
     * @param userId  学生用户ID
     * @param lessons 课时列表
     * @return 课时ID → 学习进度
     */
    private Map<Long, StudyProgress> loadProgressMap(Long userId, List<TextbookLesson> lessons) {
        if (userId == null || userId <= 0 || lessons == null || lessons.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> lessonIds = lessons.stream().map(TextbookLesson::getId).collect(Collectors.toList());
        List<StudyProgress> progressList = studyProgressMapper.selectList(
                new LambdaQueryWrapper<StudyProgress>()
                        .eq(StudyProgress::getUserId, userId)
                        .in(StudyProgress::getLessonId, lessonIds));
        Map<Long, StudyProgress> map = new HashMap<>();
        if (progressList != null) {
            for (StudyProgress progress : progressList) {
                map.put(progress.getLessonId(), progress);
            }
        }
        return map;
    }

    /**
     * 判断课时是否已完成（已学或已掌握）
     *
     * @param status 学习状态
     * @return 是否已完成
     */
    private boolean isFinished(Integer status) {
        return status != null && (status == STATUS_STUDIED || status == STATUS_MASTERED);
    }

    /**
     * 计算百分比完成率
     *
     * @param done  已完成数量
     * @param total 总数量
     * @return 完成率（0-100，保留两位小数）
     */
    private double calcRate(Integer done, Integer total) {
        int d = done == null ? 0 : done;
        int t = total == null ? 0 : total;
        return t > 0 ? Math.round(d * 10000.0 / t) / 100.0 : 0.0;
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
     * 教材实体转视图对象
     *
     * @param textbook   教材实体
     * @param subjectMap 学科映射
     * @return 教材视图对象
     */
    private TextbookVO convertToVO(Textbook textbook, Map<Long, SubjectVO> subjectMap) {
        TextbookVO vo = new TextbookVO();
        vo.setId(textbook.getId());
        vo.setSubjectCode(textbook.getSubjectCode());
        vo.setGrade(textbook.getGrade());
        vo.setSemester(textbook.getSemester());
        vo.setPublisher(textbook.getPublisher());
        vo.setTitle(textbook.getTitle());
        if (textbook.getSubjectId() != null && subjectMap != null) {
            SubjectVO subject = subjectMap.get(textbook.getSubjectId());
            if (subject != null) {
                vo.setSubjectName(subject.getName());
                vo.setSubjectColor(subject.getColor());
                vo.setSubjectIcon(subject.getIcon());
            }
        }
        return vo;
    }

    /**
     * 课时实体转视图对象（合并学习进度）
     *
     * @param lesson   课时实体
     * @param progress 学习进度，可为空
     * @return 课时视图对象
     */
    private LessonVO convertLesson(TextbookLesson lesson, StudyProgress progress) {
        LessonVO vo = new LessonVO();
        BeanUtils.copyProperties(lesson, vo);
        if (progress != null) {
            vo.setStatus(progress.getStatus());
            vo.setMastery(progress.getMastery());
            vo.setStudyMinutes(progress.getStudyMinutes());
            vo.setLastStudyDate(progress.getLastStudyDate());
            vo.setNote(progress.getNote());
        } else {
            vo.setStatus(0);
            vo.setStudyMinutes(0);
        }
        return vo;
    }

    /**
     * 口算记录实体转视图对象
     *
     * @param record 口算记录
     * @return 口算记录视图对象
     */
    private OralCalcRecordVO convertRecord(OralCalcRecord record) {
        OralCalcRecordVO vo = new OralCalcRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}