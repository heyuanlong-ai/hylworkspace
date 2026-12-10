package com.example.diary.service;

import com.example.diary.dto.response.FamilyDashboardVO;

/**
 * 家庭学习看板服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface DashboardService {

    /**
     * 查询家庭学习看板聚合数据
     *
     * @param operatorId 当前登录用户ID（家长或学生）
     * @param viewUserId 查看目标学生ID，为空表示查看自己
     * @return 看板聚合数据
     */
    FamilyDashboardVO getFamilyDashboard(Long operatorId, Long viewUserId);
}