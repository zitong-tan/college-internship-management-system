package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.UpdateSystemConfigRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.SystemConfigResponse;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {
    
    /**
     * 获取系统配置
     *
     * @return 系统配置
     */
    SystemConfigResponse getSystemConfig();
    
    /**
     * 更新系统配置
     *
     * @param request 更新请求
     * @return 系统配置
     */
    SystemConfigResponse updateSystemConfig(UpdateSystemConfigRequest request);
}
