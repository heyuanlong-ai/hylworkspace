package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.dto.response.ExamOverviewVO;
import com.example.diary.entity.ExamPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 教资备考计划Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface ExamPlanMapper extends BaseMapper<ExamPlan> {

    /**
     * 统计指定用户的备考计划完成情况
     * 对应 Excel 01_总览 的统计公式
     *
     * @param userId 用户ID
     * @return 进度看板数据（部分字段由 Service 补充）
     */
    ExamOverviewVO selectPlanStats(@Param("userId") Long userId);
}