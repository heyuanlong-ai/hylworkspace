package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.StudyProgress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学生学习进度Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface StudyProgressMapper extends BaseMapper<StudyProgress> {

    /**
     * 统计指定用户某教材的课时进度
     *
     * @param userId     学生用户ID
     * @param textbookId 教材ID
     * @return 已学课时数（状态为已学或已掌握）
     */
    Integer countFinishedLessons(@Param("userId") Long userId, @Param("textbookId") Long textbookId);
}