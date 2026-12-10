package com.example.diary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PasswordUtil 单元测试
 *
 * @author diary-system
 * @since 1.0.0
 */
@DisplayName("密码加密工具测试")
class PasswordUtilTest {

    @Test
    @DisplayName("加密后可以校验通过")
    void encodeAndMatches_shouldPass() {
        String rawPassword = "123456";
        String encoded = PasswordUtil.encode(rawPassword);

        assertTrue(PasswordUtil.matches(rawPassword, encoded));
    }

    @Test
    @DisplayName("错误密码校验不通过")
    void matches_shouldFailWithWrongPassword() {
        String encoded = PasswordUtil.encode("123456");

        assertFalse(PasswordUtil.matches("654321", encoded));
    }

    @Test
    @DisplayName("相同明文每次加密结果不同（盐值随机）")
    void encode_shouldProduceDifferentHash() {
        String encoded1 = PasswordUtil.encode("123456");
        String encoded2 = PasswordUtil.encode("123456");

        assertNotEquals(encoded1, encoded2);
        assertTrue(PasswordUtil.matches("123456", encoded1));
        assertTrue(PasswordUtil.matches("123456", encoded2));
    }

    @Test
    @DisplayName("入参为空时的边界处理")
    void encodeAndMatches_shouldHandleNull() {
        assertNull(PasswordUtil.encode(null));
        assertFalse(PasswordUtil.matches(null, "hash"));
        assertFalse(PasswordUtil.matches("123456", null));
    }
}