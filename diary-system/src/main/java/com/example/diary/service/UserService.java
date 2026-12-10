package com.example.diary.service;

import com.example.diary.dto.request.LoginRequest;
import com.example.diary.dto.request.RegisterRequest;
import com.example.diary.dto.response.LoginResponse;
import com.example.diary.dto.response.UserInfoVO;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 用户登录
     *
     * @param request 登录请求参数
     * @return 登录响应信息
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     *
     * @param request 注册请求参数
     * @return 注册成功的用户ID
     */
    Long register(RegisterRequest request);

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 查询家长名下的孩子列表（家庭版）
     *
     * @param parentId 家长用户ID
     * @return 孩子信息列表
     */
    List<UserInfoVO> listChildren(Long parentId);

    /**
     * 解析数据查看目标用户（家长可查看名下孩子的数据）
     *
     * @param currentUserId 当前登录用户ID
     * @param targetUserId  目标用户ID，为空表示查看自己
     * @return 实际要查询的用户ID
     */
    Long resolveViewUserId(Long currentUserId, Long targetUserId);
}