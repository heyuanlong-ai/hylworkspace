package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 口算练习记录视图对象
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "口算练习记录")
public class OralCalcRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID", example = "1")
    private Long id;

    @Schema(description = "学生用户ID", example = "2")
    private Long userId;

    @Schema(description = "总题数", example = "20")
    private Integer total;

    @Schema(description = "正确题数", example = "18")
    private Integer correct;

    @Schema(description = "用时（秒）", example = "180")
    private Integer durationSeconds;

    @Schema(description = "错题，多个用英文逗号分隔", example = "7÷2,38÷9")
    private String wrongList;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "练习日期", example = "2026-12-03")
    private LocalDate practiceDate;
}