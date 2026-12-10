package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(name = "DiaryWithUserVO", description = "日记详情VO(含用户信息)")
public class DiaryWithUserVO {

    private Long id;
    private Long userId;
    private String nickname;  // 用户昵称，从用户表来
    private String title;
    private String content;
    private Integer mood;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2023-10-01 12:34:56")
    private LocalDateTime createTime;
}
