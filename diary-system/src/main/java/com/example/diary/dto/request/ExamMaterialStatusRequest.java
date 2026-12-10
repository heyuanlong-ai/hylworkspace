package com.example.diary.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 教资资料清单状态更新请求DTO
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "教资资料清单状态更新请求")
public class ExamMaterialStatusRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态：待办 / 已办
     */
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "^(待办|已办)$", message = "状态只能是 待办 或 已办")
    @Schema(description = "状态：待办 / 已办", example = "已办")
    private String status;
}