package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.OralCalcRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 口算练习记录Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface OralCalcRecordMapper extends BaseMapper<OralCalcRecord> {

    /**
     * 统计指定用户的口算练习总题数与正确题数
     *
     * @param userId 学生用户ID
     * @return 汇总结果，字段为 total 与 correct
     */
    OralCalcRecord selectSummary(@Param("userId") Long userId);
}