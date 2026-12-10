package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.Subject;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学科Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface SubjectMapper extends BaseMapper<Subject> {
}