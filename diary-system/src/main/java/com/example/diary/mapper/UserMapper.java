package com.example.diary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diary.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 *
 * @author diary-system
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    List<User> selectByUsernameLike(@Param("username") String username);

    /**
     * 批量更新用户状态（XML方式示例）
     * 复杂SQL推荐写在XML中，可读性更好
     *
     * @param ids    用户ID列表
     * @param status 目标状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
