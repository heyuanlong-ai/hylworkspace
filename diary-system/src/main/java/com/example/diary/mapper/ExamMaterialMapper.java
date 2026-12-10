package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.ExamMaterial;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教资备考资料Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface ExamMaterialMapper extends BaseMapper<ExamMaterial> {
}