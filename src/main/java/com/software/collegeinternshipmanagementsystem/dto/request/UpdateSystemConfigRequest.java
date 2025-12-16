package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 更新系统配置请求
 */
@Data
public class UpdateSystemConfigRequest {
    
    @NotBlank(message = "配置键不能为空")
    private String configKey;
    
    @NotBlank(message = "配置值不能为空")
    private String configValue;
    
    private String description;
}
