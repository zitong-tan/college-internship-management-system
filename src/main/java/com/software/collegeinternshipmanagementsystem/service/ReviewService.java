package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.AdminReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.BatchReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.TeacherReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.BatchReviewResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;

/**
 * 审核服务接口
 */
public interface ReviewService {
    
    /**
     * 获取待审核申报列表
     * @param pageRequest 分页请求
     * @param userId 用户ID
     * @param role 用户角色
     * @return 待审核申报列表
     */
    PageResult<InternshipApplicationResponse> getPendingApplications(PageRequest pageRequest, Long userId, String role);
    
    /**
     * 教师审核
     * @param applicationId 申报ID
     * @param request 审核请求
     * @param reviewerId 审核人ID
     * @param reviewerName 审核人姓名
     */
    void teacherReview(Long applicationId, TeacherReviewRequest request, Long reviewerId, String reviewerName);
    
    /**
     * 管理员审核
     * @param applicationId 申报ID
     * @param request 审核请求
     * @param reviewerId 审核人ID
     * @param reviewerName 审核人姓名
     */
    void adminReview(Long applicationId, AdminReviewRequest request, Long reviewerId, String reviewerName);
    
    /**
     * 批量审核
     * @param request 批量审核请求
     * @param reviewerId 审核人ID
     * @param reviewerName 审核人姓名
     * @param role 审核人角色
     * @return 批量审核结果
     */
    BatchReviewResponse batchReview(BatchReviewRequest request, Long reviewerId, String reviewerName, String role);
}
