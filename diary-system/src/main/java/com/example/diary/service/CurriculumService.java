package com.example.diary.service;

import com.example.diary.dto.request.OralCalcSubmitRequest;
import com.example.diary.dto.request.StudyProgressUpdateRequest;
import com.example.diary.dto.response.CurriculumTreeVO;
import com.example.diary.dto.response.LessonVO;
import com.example.diary.dto.response.OralCalcRecordVO;
import com.example.diary.dto.response.OralCalcStatsVO;
import com.example.diary.dto.response.OralCalcVO;
import com.example.diary.dto.response.TextbookVO;
import com.example.diary.dto.response.WrongQuestionVO;

import java.util.List;

/**
 * 教材学习服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface CurriculumService {

    /**
     * 查询教材列表（含指定学生的课时完成进度）
     *
     * @param userId   学生用户ID
     * @param grade    年级，为空不过滤
     * @param semester 学期，为空不过滤
     * @return 教材列表
     */
    List<TextbookVO> listTextbooks(Long userId, String grade, String semester);

    /**
     * 查询教材目录树（教材 → 单元 → 课时，含学习进度）
     *
     * @param userId     学生用户ID
     * @param textbookId 教材ID
     * @return 教材目录树
     */
    CurriculumTreeVO getTree(Long userId, Long textbookId);

    /**
     * 查询指定单元的课时列表
     *
     * @param userId 学生用户ID
     * @param unitId 单元ID
     * @return 课时列表
     */
    List<LessonVO> listLessons(Long userId, Long unitId);

    /**
     * 更新课时学习进度（家长可代孩子操作）
     *
     * @param userId     学生用户ID
     * @param operatorId 实际操作人ID
     * @param request    更新请求
     * @return 更新后的课时信息
     */
    LessonVO updateProgress(Long userId, Long operatorId, StudyProgressUpdateRequest request);

    /**
     * 查询口算题库
     *
     * @param textbookId 教材ID
     * @param unitId     单元ID，为空则按教材取题
     * @param limit      取题数量，为空默认 10 题
     * @return 口算题目列表
     */
    List<OralCalcVO> listOralCalc(Long textbookId, Long unitId, Integer limit);

    /**
     * 提交口算练习结果
     *
     * @param userId     学生用户ID
     * @param operatorId 实际操作人ID
     * @param request    提交请求
     * @return 本次练习记录
     */
    OralCalcRecordVO submitOralCalc(Long userId, Long operatorId, OralCalcSubmitRequest request);

    /**
     * 查询口算练习统计
     *
     * @param userId 学生用户ID
     * @return 口算统计
     */
    OralCalcStatsVO getOralCalcStats(Long userId);

    /**
     * 查询口算错题本
     *
     * @param userId 学生用户ID
     * @param limit  返回条数，为空默认 20 条
     * @return 按答错次数倒序排列的错题列表
     */
    List<WrongQuestionVO> listWrongQuestions(Long userId, Integer limit);
}