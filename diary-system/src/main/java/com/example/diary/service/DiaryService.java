package com.example.diary.service;

import com.example.diary.common.PageResult;
import com.example.diary.dto.request.DiaryAddRequest;
import com.example.diary.dto.request.DiaryPageRequest;
import com.example.diary.dto.request.DiaryUpdateRequest;
import com.example.diary.dto.response.DiaryStatsVO;
import com.example.diary.dto.response.DiaryVO;

import java.util.List;

/**
 * 日记服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface DiaryService {

    /**
     * 新增日记
     *
     * @param userId  用户ID
     * @param request 新增日记请求
     * @return 日记ID
     */
    Long addDiary(Long userId, DiaryAddRequest request);

    /**
     * 更新日记
     *
     * @param userId  用户ID
     * @param request 更新日记请求
     */
    void updateDiary(Long userId, DiaryUpdateRequest request);

    /**
     * 删除日记
     *
     * @param userId  用户ID
     * @param diaryId 日记ID
     */
    void deleteDiary(Long userId, Long diaryId);

    /**
     * 根据ID获取日记详情
     *
     * @param userId  用户ID
     * @param diaryId 日记ID
     * @return 日记详情
     */
    DiaryVO getDiaryDetail(Long userId, Long diaryId);

    /**
     * 分页查询日记列表
     *
     * @param userId  用户ID
     * @param request 分页查询请求
     * @return 分页结果
     */
    PageResult<DiaryVO> pageDiary(Long userId, DiaryPageRequest request);

    /**
     * 查询当前用户今天的日记列表
     *
     * @param userId 用户ID
     * @return 今日日记列表，按置顶和创建时间倒序
     */
    List<DiaryVO> getTodayDiaries(Long userId);

    /**
     * 统计当前用户的日记数据
     *
     * @param userId 用户ID
     * @return 统计数据，包含总数、总工时、按月统计和标签统计
     */
    DiaryStatsVO getDiaryStats(Long userId);
}