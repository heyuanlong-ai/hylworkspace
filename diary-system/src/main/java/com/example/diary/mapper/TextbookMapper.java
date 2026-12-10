package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.Textbook;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教材Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface TextbookMapper extends BaseMapper<Textbook> {
}