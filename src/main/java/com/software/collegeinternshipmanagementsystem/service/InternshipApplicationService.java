package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.InternshipApplicationRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;

/**
 * 实习申报服务接口
 */
public interface InternshipApplicationService {
    
    /**
     * 创建实习申报
     * @param request 申报请求
     * @param studentId 学生ID
     * @return 申报响应
     */
    InternshipApplicationResponse createApplication(InternshipApplicationRequest request, Long studentId);
    
    /**
     * 获取申报详情
     * @param id 申报ID
     * @param userId 用户ID
     * @return 申报响应
     */
    InternshipApplicationResponse getApplicationById(Long id, Long userId);
    
    /**
     * 获取申报列表
     * @param pageRequest 分页请求
     * @param studentId 学生ID
     * @return 分页结果
     */
    PageResult<InternshipApplicationResponse> getApplicationList(PageRequest pageRequest, Long studentId);
    
    /**
     * 修改申报
     * @param id 申报ID
     * @param request 申报请求
     * @param studentId 学生ID
     * @return 申报响应
     */
    InternshipApplicationResponse updateApplication(Long id, InternshipApplicationRequest request, Long studentId);
    
    /**
     * 撤销申报
     * @param id 申报ID
     * @param studentId 学生ID
     */
    void cancelApplication(Long id, Long studentId);
}
