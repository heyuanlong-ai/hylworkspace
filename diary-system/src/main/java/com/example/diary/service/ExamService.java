package com.example.diary.service;

import com.example.diary.common.PageResult;
import com.example.diary.dto.request.ExamMockUpdateRequest;
import com.example.diary.dto.request.ExamPlanCheckRequest;
import com.example.diary.dto.request.ExamPlanQueryRequest;
import com.example.diary.dto.request.ExamRecallUpdateRequest;
import com.example.diary.dto.response.ExamMaterialVO;
import com.example.diary.dto.response.ExamMockVO;
import com.example.diary.dto.response.ExamOverviewVO;
import com.example.diary.dto.response.ExamPlanVO;
import com.example.diary.dto.response.ExamRecallVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 教资备考服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface ExamService {

    /**
     * 查询备考进度看板（对应 Excel 01_总览）
     *
     * @param userId 用户ID
     * @return 进度看板数据
     */
    ExamOverviewVO getOverview(Long userId);

    /**
     * 查询指定日期的备考计划
     *
     * @param userId 用户ID
     * @param date   日期，为空取今天
     * @return 计划详情，该日期不在计划区间时返回 null
     */
    ExamPlanVO getDayPlan(Long userId, LocalDate date);

    /**
     * 查询指定日期的全部备考计划（一天可能安排多个科目）
     *
     * @param userId 用户ID
     * @param date   日期，为空取今天
     * @return 计划列表，无计划时返回空列表
     */
    List<ExamPlanVO> listDayPlans(Long userId, LocalDate date);

    /**
     * 分页查询备考计划
     *
     * @param userId  用户ID
     * @param request 查询请求
     * @return 分页结果
     */
    PageResult<ExamPlanVO> pagePlan(Long userId, ExamPlanQueryRequest request);

    /**
     * 打卡（完成 / 未完成 / 取消）
     *
     * @param userId  用户ID
     * @param planId  计划ID
     * @param request 打卡请求
     * @return 打卡后的计划信息
     */
    ExamPlanVO checkPlan(Long userId, Long planId, ExamPlanCheckRequest request);

    /**
     * 查询背诵追踪列表
     *
     * @param userId  用户ID
     * @param onlyDue 是否只返回今日应复习的条目
     * @return 背诵列表
     */
    List<ExamRecallVO> listRecall(Long userId, Boolean onlyDue);

    /**
     * 更新背诵进度（首背日期 / 复习日期 / 掌握度）
     *
     * @param userId  用户ID
     * @param id      背诵ID
     * @param request 更新请求
     * @return 更新后的背诵信息
     */
    ExamRecallVO updateRecall(Long userId, Long id, ExamRecallUpdateRequest request);

    /**
     * 查询模考记录列表
     *
     * @param userId 用户ID
     * @return 模考记录列表
     */
    List<ExamMockVO> listMock(Long userId);

    /**
     * 更新模考记录
     *
     * @param userId  用户ID
     * @param id      模考ID
     * @param request 更新请求
     * @return 更新后的模考信息
     */
    ExamMockVO updateMock(Long userId, Long id, ExamMockUpdateRequest request);

    /**
     * 查询备考资料清单
     *
     * @param userId   用户ID
     * @param category 类别，为空查全部
     * @return 资料列表
     */
    List<ExamMaterialVO> listMaterial(Long userId, String category);

    /**
     * 更新资料状态（待办 / 已办）
     *
     * @param userId 用户ID
     * @param id     资料ID
     * @param status 状态
     * @return 更新后的资料信息
     */
    ExamMaterialVO updateMaterialStatus(Long userId, Long id, String status);
}