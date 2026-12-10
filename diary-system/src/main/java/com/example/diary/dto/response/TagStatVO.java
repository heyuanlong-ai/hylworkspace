package com.example.diary.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 标签统计视图对象DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "标签统计")
public class TagStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 标签名称
     */
    @Schema(description = "标签名称", example = "开发")
    private String tag;

    /**
     * 该标签出现的次数
     */
    @Schema(description = "该标签出现的次数", example = "36")
    private Long count;
}