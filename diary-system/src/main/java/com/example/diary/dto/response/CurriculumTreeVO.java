package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 教材目录树视图对象：教材 → 单元 → 课时
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教材目录树")
public class CurriculumTreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "教材信息（含整体进度）")
    private TextbookVO textbook;

    @Schema(description = "单元列表（含课时与学习进度）")
    private List<UnitVO> units;
}