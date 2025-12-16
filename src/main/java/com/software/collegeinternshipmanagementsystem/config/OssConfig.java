package com.software.collegeinternshipmanagementsystem.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云OSS配置类
 */
@Configuration
public class OssConfig {
    
    /**
     * 创建OSS客户端Bean
     */
    @Bean
    public OSS ossClient(OssProperties properties) {
        return new OSSClientBuilder().build(
            properties.getEndpoint(), 
            properties.getAccessKeyId(), 
            properties.getAccessKeySecret()
        );
    }
}
