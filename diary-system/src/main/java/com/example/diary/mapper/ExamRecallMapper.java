package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.ExamRecall;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教资背诵追踪Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface ExamRecallMapper extends BaseMapper<ExamRecall> {
}