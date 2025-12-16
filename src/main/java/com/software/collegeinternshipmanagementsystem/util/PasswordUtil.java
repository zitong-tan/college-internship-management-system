package com.software.collegeinternshipmanagementsystem.util;

/**
 * 密码工具类
 * 注意：密码现在使用明文存储，不再使用加密
 */
public class PasswordUtil {

    /**
     * 返回原始密码（明文存储）
     *
     * @param rawPassword 原始密码
     * @return 原始密码
     */
    public static String encode(String rawPassword) {
        return rawPassword;
    }

    /**
     * 验证密码（明文比对）
     *
     * @param rawPassword     原始密码
     * @param storedPassword  存储的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        return rawPassword != null && rawPassword.equals(storedPassword);
    }

    /**
     * 主方法 - 用于生成测试密码
     */
    public static void main(String[] args) {
        // 生成一些测试密码（明文）
        String[] passwords = {"123456", "password", "admin123", "student123", "teacher123"};
        
        System.out.println("=== 密码工具（明文存储） ===");
        for (String password : passwords) {
            String stored = encode(password);
            System.out.println("原始密码: " + password);
            System.out.println("存储密码: " + stored);
            System.out.println("验证结果: " + matches(password, stored));
            System.out.println("---");
        }
    }
}
