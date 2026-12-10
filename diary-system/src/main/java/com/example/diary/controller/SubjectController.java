package com.example.diary.controller;

import com.example.diary.common.Result;
import com.example.diary.dto.response.SubjectVO;
import com.example.diary.service.SubjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学科控制器
 *
 * @author diary-system
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/subject")
@RequiredArgsConstructor
@Tag(name = "学科管理", description = "学科字典查询接口")
public class SubjectController {

    private final SubjectService subjectService;

    /**
     * 查询全部学科
     *
     * @return 学科列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询学科列表", description = "返回全部学科（含主题色与图标）")
    public Result<List<SubjectVO>> list() {
        return Result.success(subjectService.listAll());
    }
}