package com.software.collegeinternshipmanagementsystem.config;

import org.springframework.context.annotation.Configuration;

/**
 * 安全配置类
 * 注意：密码现在使用明文存储，不再使用加密
 */
@Configuration
public class SecurityConfig {
    // 已移除 BCryptPasswordEncoder Bean 配置
    // 密码现在以明文形式存储在数据库中
}
