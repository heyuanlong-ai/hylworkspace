package com.example.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.entity.Subject;
import com.example.diary.mapper.SubjectMapper;
import com.example.diary.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 学科服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectMapper subjectMapper;

    @Override
    public List<SubjectVO> listAll() {
        LambdaQueryWrapper<Subject> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Subject::getSort).orderByAsc(Subject::getId);
        List<Subject> subjects = subjectMapper.selectList(queryWrapper);
        if (subjects == null || subjects.isEmpty()) {
            return new ArrayList<>();
        }
        List<SubjectVO> voList = new ArrayList<>(subjects.size());
        for (Subject subject : subjects) {
            voList.add(convertToVO(subject));
        }
        return voList;
    }

    @Override
    public SubjectVO getById(Long subjectId) {
        if (subjectId == null || subjectId <= 0) {
            return null;
        }
        Subject subject = subjectMapper.selectById(subjectId);
        return subject == null ? null : convertToVO(subject);
    }

    /**
     * 将学科实体转换为视图对象
     *
     * @param subject 学科实体
     * @return 学科视图对象
     */
    private SubjectVO convertToVO(Subject subject) {
        if (subject == null) {
            return null;
        }
        SubjectVO vo = new SubjectVO();
        BeanUtils.copyProperties(subject, vo);
        return vo;
    }
}