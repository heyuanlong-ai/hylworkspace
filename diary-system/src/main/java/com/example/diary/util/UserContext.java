package com.example.diary.util;

/**
 * 用户上下文工具类
 * 基于ThreadLocal存储当前登录用户ID，便于在请求生命周期内获取
 *
 * @author diary-system
 * @since 1.0.0
 */
public class UserContext {

    /**
     * ThreadLocal存储用户ID
     */
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    /**
     * 私有构造方法，禁止实例化
     */
    private UserContext() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 设置当前用户ID
     *
     * @param userId 用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 清除当前用户信息
     * 必须在请求结束时调用，防止内存泄漏
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}
