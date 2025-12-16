package com.software.collegeinternshipmanagementsystem.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT Token Provider 测试
 */
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        // 使用反射设置私有字段
        ReflectionTestUtils.setField(jwtTokenProvider, "secret", "test-jwt-secret-key-for-testing-purposes-only");
        ReflectionTestUtils.setField(jwtTokenProvider, "expiration", 86400000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpiration", 604800000L);
    }

    @Test
    void testGenerateAndValidateToken() {
        Long userId = 1L;
        String username = "testuser";
        String role = "student";

        // 生成 token
        String token = jwtTokenProvider.generateToken(userId, username, role);
        
        assertNotNull(token);
        assertTrue(token.length() > 0);

        // 验证 token
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void testExtractUserInfoFromToken() {
        Long userId = 123L;
        String username = "john.doe";
        String role = "teacher";

        // 生成 token
        String token = jwtTokenProvider.generateToken(userId, username, role);

        // 从 token 中提取信息
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(token));
        assertEquals(userId, jwtTokenProvider.getUserIdFromToken(token));
        assertEquals(role, jwtTokenProvider.getRoleFromToken(token));
    }

    @Test
    void testTokenNotExpired() {
        String token = jwtTokenProvider.generateToken(1L, "user", "student");
        
        // 新生成的 token 不应该过期
        assertFalse(jwtTokenProvider.isTokenExpired(token));
    }

    @Test
    void testInvalidTokenValidation() {
        String invalidToken = "invalid.token.here";
        
        // 无效的 token 应该验证失败
        assertFalse(jwtTokenProvider.validateToken(invalidToken));
    }

    @Test
    void testGenerateRefreshToken() {
        Long userId = 1L;
        String username = "testuser";

        // 生成刷新 token
        String refreshToken = jwtTokenProvider.generateRefreshToken(userId, username);
        
        assertNotNull(refreshToken);
        assertTrue(refreshToken.length() > 0);
        
        // 验证刷新 token
        assertTrue(jwtTokenProvider.validateToken(refreshToken));
    }
}
