package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学习任务Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 统计指定用户累计获得的星星数（仅已完成任务）
     *
     * @param userId 用户ID
     * @return 星星总数
     */
    Long selectStarCountByUser(@Param("userId") Long userId);
}