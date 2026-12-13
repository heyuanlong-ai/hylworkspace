package com.example.diary.constant;

/**
 * Redis Key 常量
 * 所有模块的 Redis Key 前缀统一在此维护，避免多处硬编码导致改一处漏一处
 *
 * @author diary-system
 * @since 1.5.0
 */
public final class RedisKeyConstants {
    public static final String AAA = "11111";
    /**
     * 用户登录 Token 白名单前缀，完整 Key 为 {@code diary:user:token:{userId}}
     * 由 UserServiceImpl 登录时写入，LoginInterceptor 每次请求比对
     */
    public static final String USER_TOKEN_PREFIX = "diary:user:token:";

    public static final String SYSTEM_NAME = "何益楠";

    public static final String BBB = "2222222";

    public static final String CCC = "33333333";

    private RedisKeyConstants() {
    }
}
