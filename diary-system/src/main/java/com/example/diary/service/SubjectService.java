package com.example.diary.service;

import com.example.diary.dto.response.SubjectVO;

import java.util.List;

/**
 * 学科服务接口
 *
 * @author diary-system
 * @since 1.0.0
 */
public interface SubjectService {

    /**
     * 查询全部学科（按排序号升序）
     *
     * @return 学科列表
     */
    List<SubjectVO> listAll();

    /**
     * 根据ID查询学科
     *
     * @param subjectId 学科ID
     * @return 学科信息，不存在时返回null
     */
    SubjectVO getById(Long subjectId);
}