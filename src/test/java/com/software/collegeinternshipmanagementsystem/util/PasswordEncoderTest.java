package com.software.collegeinternshipmanagementsystem.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 密码加密测试
 */
class PasswordEncoderTest {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void testPasswordEncryption() {
        String rawPassword = "password123";
        
        // 加密密码
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        // 验证加密后的密码不等于原密码
        assertNotEquals(rawPassword, encodedPassword);
        
        // 验证密码匹配
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
        
        // 验证错误密码不匹配
        assertFalse(passwordEncoder.matches("wrongpassword", encodedPassword));
    }

    @Test
    void testPasswordEncryptionIrreversibility() {
        String rawPassword = "mySecretPassword";
        
        // 同一个密码多次加密结果不同
        String encoded1 = passwordEncoder.encode(rawPassword);
        String encoded2 = passwordEncoder.encode(rawPassword);
        
        assertNotEquals(encoded1, encoded2);
        
        // 但都能匹配原密码
        assertTrue(passwordEncoder.matches(rawPassword, encoded1));
        assertTrue(passwordEncoder.matches(rawPassword, encoded2));
    }
}
