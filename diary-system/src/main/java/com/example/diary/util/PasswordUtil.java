package com.example.diary.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 * 提供密码加密和验证功能，使用BCrypt算法
 *
 * 说明：本类所有方法均为静态方法，通过私有构造方法禁止实例化，
 * 因此不能注册为Spring Bean（否则Spring会尝试实例化并抛出异常）。
 *
 * @author diary-system
 * @since 1.0.0
 */
public class PasswordUtil {

    /**
     * BCrypt密码编码器
     * strength=10 表示加密强度，数值越大越安全但越慢
     */
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(10);

    /**
     * 私有构造方法，禁止实例化
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 对密码进行加密
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        return ENCODER.encode(rawPassword);
    }

    /**
     * 验证密码是否匹配
     *
     * @param rawPassword     原始密码
     * @param encodedPassword 加密后的密码
     * @return true-匹配 false-不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return ENCODER.matches(rawPassword, encodedPassword);
    }
}