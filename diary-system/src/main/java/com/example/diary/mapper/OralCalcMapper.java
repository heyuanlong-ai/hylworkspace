package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.OralCalc;
import org.apache.ibatis.annotations.Mapper;

/**
 * 口算题库Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface OralCalcMapper extends BaseMapper<OralCalc> {
}