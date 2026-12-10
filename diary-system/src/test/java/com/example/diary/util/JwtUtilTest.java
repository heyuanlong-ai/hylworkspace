package com.example.diary.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtil 单元测试
 * 不依赖Spring容器，通过反射注入配置项
 *
 * @author diary-system
 * @since 1.0.0
 */
@DisplayName("JWT工具测试")
class JwtUtilTest {

    private static final String SECRET = "diary-system-test-secret-key-must-be-long-enough-32bytes";

    private static final Long EXPIRE = 3600000L;

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expire", EXPIRE);
        jwtUtil.init();
    }

    @Test
    @DisplayName("生成的Token可以解析出用户ID和用户名")
    void generateToken_shouldParseUserIdAndUsername() {
        String token = jwtUtil.generateToken(1001L, "admin");

        assertNotNull(token);
        assertEquals(1001L, jwtUtil.getUserIdFromToken(token));
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
    }

    @Test
    @DisplayName("合法Token校验通过")
    void validateToken_shouldReturnTrueForValidToken() {
        String token = jwtUtil.generateToken(1L, "test");

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    @DisplayName("被篡改的Token校验失败")
    void validateToken_shouldReturnFalseForTamperedToken() {
        String token = jwtUtil.generateToken(1L, "test");

        assertFalse(jwtUtil.validateToken(token + "tampered"));
        assertFalse(jwtUtil.validateToken("not-a-jwt-token"));
        assertFalse(jwtUtil.validateToken(null));
    }

    @Test
    @DisplayName("不同密钥签发的Token校验失败")
    void validateToken_shouldFailWithDifferentSecret() {
        JwtUtil other = new JwtUtil();
        ReflectionTestUtils.setField(other, "secret", "another-secret-key-with-enough-length-for-hmac");
        ReflectionTestUtils.setField(other, "expire", EXPIRE);
        other.init();

        String otherToken = other.generateToken(1L, "test");

        assertFalse(jwtUtil.validateToken(otherToken));
    }
}