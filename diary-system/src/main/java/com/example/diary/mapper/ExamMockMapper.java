package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.ExamMock;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教资模考记录Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface ExamMockMapper extends BaseMapper<ExamMock> {
}