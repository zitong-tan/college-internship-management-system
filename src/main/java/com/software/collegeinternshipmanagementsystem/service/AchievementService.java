package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementEvaluateRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementExcellenceRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementSubmitRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.AchievementResponse;

/**
 * 实习成果服务接口
 */
public interface AchievementService {
    
    /**
     * 提交成果
     * @param request 成果提交请求
     * @param studentId 学生ID
     * @return 成果响应
     */
    AchievementResponse submitAchievement(AchievementSubmitRequest request, Long studentId);
    
    /**
     * 获取成果详情
     * @param id 成果ID
     * @return 成果响应
     */
    AchievementResponse getAchievementById(Long id);
    
    /**
     * 获取成果列表
     * @param pageRequest 分页请求
     * @param studentId 学生ID (可选)
     * @param status 状态 (可选)
     * @return 分页结果
     */
    PageResult<AchievementResponse> getAchievementList(PageRequest pageRequest, Long studentId, String status);
    
    /**
     * 评价成果
     * @param id 成果ID
     * @param request 评价请求
     * @param teacherId 教师ID
     * @return 成果响应
     */
    AchievementResponse evaluateAchievement(Long id, AchievementEvaluateRequest request, Long teacherId);
    
    /**
     * 加入优秀成果库
     * @param id 成果ID
     * @param request 优秀成果请求
     * @param adminId 管理员ID
     * @return 成果响应
     */
    AchievementResponse addToExcellence(Long id, AchievementExcellenceRequest request, Long adminId);
    
    /**
     * 获取优秀成果库列表
     * @param pageRequest 分页请求
     * @param college 学院 (可选)
     * @param major 专业 (可选)
     * @param year 年份 (可选)
     * @return 分页结果
     */
    PageResult<AchievementResponse> getExcellenceList(PageRequest pageRequest, String college, String major, String year);
}
