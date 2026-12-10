package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.diary.dto.response.*;
import com.example.diary.mapper.TaskMapper;
import com.example.diary.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 家庭学习看板服务实现类
 * 聚合孩子学习进度、今日任务、口算统计与家长教资备考进展
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    /**
     * 任务状态：已完成
     */
    private static final int STATUS_DONE = 1;

    /**
     * 默认年级
     */
    private static final String DEFAULT_GRADE = "二年级";

    /**
     * 口算正确率建议阈值
     */
    private static final double CALC_ACCURACY_LINE = 90.0;

    private final UserService userService;

    private final TaskService taskService;

    private final CurriculumService curriculumService;

    private final ExamService examService;

    private final TaskMapper taskMapper;

    @Override
    public FamilyDashboardVO getFamilyDashboard(Long operatorId, Long viewUserId) {
        // 家长可查看孩子数据，学生只能查看自己，越权由 resolveViewUserId 拦截
        Long studentId = userService.resolveViewUserId(operatorId, viewUserId);

        FamilyDashboardVO dashboard = new FamilyDashboardVO();
        UserInfoVO viewUser = userService.getUserInfo(studentId);
        dashboard.setViewUser(viewUser);
        dashboard.setChildren(userService.listChildren(operatorId));

        // 今日任务与完成率
        List<TaskVO> todayTasks = taskService.listToday(studentId);
        int taskTotal = todayTasks.size();
        int taskDone = 0;
        for (TaskVO task : todayTasks) {
            if (task.getStatus() != null && task.getStatus() == STATUS_DONE) {
                taskDone++;
            }
        }
        dashboard.setTodayTasks(todayTasks);
        dashboard.setTaskTotal(taskTotal);
        dashboard.setTaskDone(taskDone);
        dashboard.setTaskRate(taskTotal > 0 ? Math.round(taskDone * 10000.0 / taskTotal) / 100.0 : 0.0);

        // 累计星星
        Long starCount = taskMapper.selectStarCountByUser(studentId);
        dashboard.setStarCount(starCount == null ? 0L : starCount);

        // 教材进度
        String grade = viewUser != null && StrUtil.isNotBlank(viewUser.getGrade())
                ? viewUser.getGrade() : DEFAULT_GRADE;
        List<TextbookVO> textbooks = curriculumService.listTextbooks(studentId, grade, null);
        dashboard.setTextbooks(textbooks);

        // 口算统计
        OralCalcStatsVO oralCalc = curriculumService.getOralCalcStats(studentId);
        dashboard.setOralCalc(oralCalc);

        // 家长本人的教资备考进度
        dashboard.setExam(examService.getOverview(operatorId));

        // 今日学习建议
        dashboard.setSuggestion(buildSuggestion(studentId, todayTasks, taskDone, textbooks, oralCalc));

        log.info("生成家庭学习看板，操作人ID：{}，学生ID：{}，今日任务 {}/{}",
                operatorId, studentId, taskDone, taskTotal);
        return dashboard;
    }

    /**
     * 生成今日学习建议
     *
     * @param studentId  学生用户ID
     * @param todayTasks 今日任务
     * @param taskDone   已完成任务数
     * @param textbooks  教材进度
     * @param oralCalc   口算统计
     * @return 建议文案
     */
    private String buildSuggestion(Long studentId, List<TaskVO> todayTasks, int taskDone,
                                   List<TextbookVO> textbooks, OralCalcStatsVO oralCalc) {
        int total = todayTasks == null ? 0 : todayTasks.size();
        if (total > 0 && taskDone < total) {
            for (TaskVO task : todayTasks) {
                if (task.getStatus() == null || task.getStatus() != STATUS_DONE) {
                    return "今天还有 " + (total - taskDone) + " 项任务没完成，建议先做「" + task.getTitle() + "」";
                }
            }
        }

        String nextLesson = findNextLesson(studentId, textbooks);
        if (StrUtil.isNotBlank(nextLesson)) {
            return "今天任务已全部完成，可以预习" + nextLesson;
        }

        if (oralCalc != null && oralCalc.getTotal() != null && oralCalc.getTotal() > 0
                && oralCalc.getAccuracy() != null && oralCalc.getAccuracy() < CALC_ACCURACY_LINE) {
            return "口算正确率 " + oralCalc.getAccuracy() + "%，建议每天练 10 道口算题巩固";
        }

        if (total > 0) {
            return "今天的任务已经全部完成，继续保持！";
        }
        return "今天还没有布置任务，家长可以按教材布置 2~3 项学习任务";
    }

    /**
     * 查找第一本未学完教材中的下一个待学课时
     *
     * @param studentId 学生用户ID
     * @param textbooks 教材进度列表
     * @return 建议文案，找不到时返回空串
     */
    private String findNextLesson(Long studentId, List<TextbookVO> textbooks) {
        if (textbooks == null || textbooks.isEmpty()) {
            return "";
        }
        for (TextbookVO textbook : textbooks) {
            int total = textbook.getLessonTotal() == null ? 0 : textbook.getLessonTotal();
            int done = textbook.getLessonDone() == null ? 0 : textbook.getLessonDone();
            if (total <= 0 || done >= total) {
                continue;
            }
            CurriculumTreeVO tree = curriculumService.getTree(studentId, textbook.getId());
            List<UnitVO> units = tree.getUnits();
            if (units == null) {
                continue;
            }
            for (UnitVO unit : units) {
                List<LessonVO> lessons = unit.getLessons();
                if (lessons == null) {
                    continue;
                }
                for (LessonVO lesson : lessons) {
                    if (lesson.getStatus() != null && lesson.getStatus() == 0) {
                        String subject = StrUtil.isNotBlank(textbook.getSubjectName())
                                ? textbook.getSubjectName() : "";
                        return subject + unit.getTitle() + "《" + lesson.getTitle() + "》";
                    }
                }
            }
        }
        return "";
    }
}