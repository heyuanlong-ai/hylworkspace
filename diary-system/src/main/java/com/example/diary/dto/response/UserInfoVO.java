package com.example.diary.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息视图对象DTO
 * 与登录响应区分开，避免把Token暴露在查询用户信息的接口中
 *
 * @author diary-system
 * @since 1.0.0
 */
@Data
@Schema(description = "用户信息")
public class UserInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "admin")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "小明")
    private String nickname;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱", example = "test@example.com")
    private String email;

    /**
     * 头像
     */
    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    /**
     * 角色：student-学生 parent-家长
     */
    @Schema(description = "角色：student-学生 parent-家长", example = "student")
    private String role;

    /**
     * 年级
     */
    @Schema(description = "年级", example = "二年级")
    private String grade;

    /**
     * 所属家长ID
     */
    @Schema(description = "所属家长ID", example = "1")
    private Long parentId;

    /**
     * 状态：0-禁用 1-正常
     */
    @Schema(description = "状态：0-禁用 1-正常", example = "1")
    private Integer status;

    /**
     * 注册时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "注册时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}