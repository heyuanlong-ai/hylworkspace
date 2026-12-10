package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.dto.response.DiaryWithUserVO;
import com.example.diary.entity.Diary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 日记Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {

    /**
     * 统计每个用户的日记数量
     *
     * @return 统计结果列表：key 为 userId，value 为日记数量
     */
    List<Map<String, Object>> countByUser();

    /**
     * 统计指定用户的日记总数与累计工时
     *
     * @param userId 用户ID
     * @return 统计结果：totalCount 为日记总数，totalHours 为累计工时
     */
    Map<String, Object> selectSummaryByUser(@Param("userId") Long userId);

    /**
     * 按月统计指定用户的日记数量与工时
     *
     * @param userId 用户ID
     * @return 统计结果列表：month 为月份，count 为数量，hours 为工时
     */
    List<Map<String, Object>> selectMonthStatsByUser(@Param("userId") Long userId);

    /**
     * 统计指定用户的累计学习分钟数
     *
     * @param userId 用户ID
     * @return 累计学习分钟数
     */
    Long selectTotalStudyMinutes(@Param("userId") Long userId);

    /**
     * 统计指定用户在某个日期区间内的学习分钟数
     *
     * @param userId    用户ID
     * @param startDate 开始日期（含），格式 yyyy-MM-dd
     * @param endDate   结束日期（含），格式 yyyy-MM-dd
     * @return 学习分钟数
     */
    Long selectStudyMinutesBetween(@Param("userId") Long userId,
                                   @Param("startDate") String startDate,
                                   @Param("endDate") String endDate);

    /**
     * 按学科统计指定用户的学习分钟数与日志篇数
     *
     * @param userId 用户ID
     * @return 统计结果列表：subjectId、minutes、count
     */
    List<Map<String, Object>> selectSubjectStatsByUser(@Param("userId") Long userId);

    /**
     * 查询指定用户所有有学习记录的日期（去重、倒序）
     *
     * @param userId 用户ID
     * @return 日期列表，格式 yyyy-MM-dd
     */
    List<String> selectLogDatesByUser(@Param("userId") Long userId);

    /**
     * 根据日记ID查询日记详情（带用户信息）
     * @param diaryId 日记ID
     * @return 日记详情（含用户昵称）
     */
    DiaryWithUserVO selectDiaryWithUserById(@Param("diaryId") Long diaryId);
}