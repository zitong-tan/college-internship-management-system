package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.WarningHandleRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.WarningResponse;

import java.util.List;

/**
 * 异常预警服务接口
 */
public interface WarningService {
    
    /**
     * 获取预警列表
     */
    List<WarningResponse> getWarningList(Long teacherId, String status);
    
    /**
     * 处理预警
     */
    WarningResponse handleWarning(Long id, WarningHandleRequest request, Long teacherId);
    
    /**
     * 生成预警(定时任务调用)
     */
    void generateWarnings();
}
