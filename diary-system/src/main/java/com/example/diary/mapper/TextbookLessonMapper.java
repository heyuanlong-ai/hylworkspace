package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.TextbookLesson;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教材课时Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface TextbookLessonMapper extends BaseMapper<TextbookLesson> {
}