package com.example.diary.common;

import lombok.Getter;

/**
 * 统一返回结果状态码枚举
 * 遵循阿里巴巴开发手册：错误码为字符串类型，共 5 位，前两位为错误级别，后三位为编号
 *
 * @author diary-system
 * @since 1.0.0
 */
@Getter
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS("00000", "操作成功"),

    /**
     * 用户端错误 A 开头
     */
    USER_PARAM_ERROR("A0400", "用户请求参数错误"),
    USER_NOT_LOGIN("A0401", "用户未登录或登录已过期"),
    USER_LOGIN_FAILED("A0200", "用户名或密码错误"),
    USER_NOT_EXIST("A0201", "用户不存在"),
    USER_ALREADY_EXIST("A0202", "用户已存在"),
    USER_PASSWORD_ERROR("A0203", "密码错误"),

    /**
     * 系统端错误 B 开头
     */
    SYSTEM_ERROR("B0001", "系统执行出错"),
    SYSTEM_TIMEOUT("B0100", "系统执行超时"),

    /**
     * 第三方服务错误 C 开头
     */
    REDIS_ERROR("C0300", "缓存服务出错"),
    DATABASE_ERROR("C0200", "数据库服务出错");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误信息
     */
    private final String message;

    ResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
