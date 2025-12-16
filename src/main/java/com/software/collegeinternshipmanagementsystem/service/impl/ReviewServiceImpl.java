package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.AdminReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.BatchReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.TeacherReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.BatchReviewResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;
import com.software.collegeinternshipmanagementsystem.entity.InternshipApplication;
import com.software.collegeinternshipmanagementsystem.entity.ReviewHistory;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.ApplicationDocumentMapper;
import com.software.collegeinternshipmanagementsystem.mapper.InternshipApplicationMapper;
import com.software.collegeinternshipmanagementsystem.mapper.ReviewHistoryMapper;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审核服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    
    private final InternshipApplicationMapper applicationMapper;
    private final ReviewHistoryMapper reviewHistoryMapper;
    private final UserMapper userMapper;
    private final ApplicationDocumentMapper documentMapper;
    
    @Override
    public PageResult<InternshipApplicationResponse> getPendingApplications(PageRequest pageRequest, Long userId, String role) {
        Page<InternshipApplication> page = new Page<>(pageRequest.getCurrent(), pageRequest.getSize());
        
        LambdaQueryWrapper<InternshipApplication> wrapper = new LambdaQueryWrapper<>();
        
        // 根据角色过滤待审核状态
        if ("teacher".equals(role)) {
            wrapper.eq(InternshipApplication::getStatus, "pending_teacher_review");
        } else if ("admin".equals(role)) {
            wrapper.eq(InternshipApplication::getStatus, "pending_admin_review");
        } else {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        wrapper.orderByDesc(InternshipApplication::getCreateTime);
        
        IPage<InternshipApplication> result = applicationMapper.selectPage(page, wrapper);
        
        List<InternshipApplicationResponse> responseList = result.getRecords().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return PageResult.of(responseList, result.getTotal(), pageRequest.getCurrent(), pageRequest.getSize());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void teacherReview(Long applicationId, TeacherReviewRequest request, Long reviewerId, String reviewerName) {
        // 查询申报
        InternshipApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证状态
        if (!"pending_teacher_review".equals(application.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_MODIFIABLE);
        }
        
        // 更新申报状态
        String newStatus;
        String action;
        if (request.getApproved()) {
            newStatus = "pending_admin_review";
            action = "teacher_approved";
        } else {
            newStatus = "teacher_rejected";
            action = "teacher_rejected";
        }
        
        application.setStatus(newStatus);
        application.setUpdateTime(LocalDateTime.now());
        applicationMapper.updateById(application);
        
        // 记录审核历史
        ReviewHistory history = new ReviewHistory();
        history.setApplicationId(applicationId);
        history.setReviewerId(reviewerId);
        history.setReviewerName(reviewerName);
        history.setRole("teacher");
        history.setAction(action);
        history.setComment(request.getComment());
        history.setCreateTime(LocalDateTime.now());
        reviewHistoryMapper.insert(history);
        
        log.info("教师审核完成: applicationId={}, approved={}, reviewerId={}", applicationId, request.getApproved(), reviewerId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminReview(Long applicationId, AdminReviewRequest request, Long reviewerId, String reviewerName) {
        // 查询申报
        InternshipApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证状态
        if (!"pending_admin_review".equals(application.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_MODIFIABLE);
        }
        
        // 更新申报状态
        String newStatus;
        String action;
        if (request.getApproved()) {
            newStatus = "approved";
            action = "admin_approved";
        } else {
            newStatus = "admin_rejected";
            action = "admin_rejected";
        }
        
        application.setStatus(newStatus);
        application.setUpdateTime(LocalDateTime.now());
        applicationMapper.updateById(application);
        
        // 记录审核历史
        ReviewHistory history = new ReviewHistory();
        history.setApplicationId(applicationId);
        history.setReviewerId(reviewerId);
        history.setReviewerName(reviewerName);
        history.setRole("admin");
        history.setAction(action);
        history.setComment(request.getComment());
        history.setCreateTime(LocalDateTime.now());
        reviewHistoryMapper.insert(history);
        
        log.info("管理员审核完成: applicationId={}, approved={}, reviewerId={}", applicationId, request.getApproved(), reviewerId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchReviewResponse batchReview(BatchReviewRequest request, Long reviewerId, String reviewerName, String role) {
        int successCount = 0;
        int failureCount = 0;
        
        for (Long applicationId : request.getApplicationIds()) {
            try {
                if ("teacher".equals(role)) {
                    TeacherReviewRequest reviewRequest = new TeacherReviewRequest();
                    reviewRequest.setApproved(request.getApproved());
                    reviewRequest.setComment(request.getComment());
                    teacherReview(applicationId, reviewRequest, reviewerId, reviewerName);
                } else if ("admin".equals(role)) {
                    AdminReviewRequest reviewRequest = new AdminReviewRequest();
                    reviewRequest.setApproved(request.getApproved());
                    reviewRequest.setComment(request.getComment());
                    adminReview(applicationId, reviewRequest, reviewerId, reviewerName);
                } else {
                    throw new BusinessException(ErrorCode.NO_PERMISSION);
                }
                successCount++;
            } catch (Exception e) {
                log.error("批量审核失败: applicationId={}, error={}", applicationId, e.getMessage());
                failureCount++;
            }
        }
        
        return BatchReviewResponse.builder()
                .successCount(successCount)
                .failureCount(failureCount)
                .totalCount(request.getApplicationIds().size())
                .build();
    }
    
    /**
     * 转换为响应对象
     */
    private InternshipApplicationResponse convertToResponse(InternshipApplication application) {
        InternshipApplicationResponse response = new InternshipApplicationResponse();
        BeanUtils.copyProperties(application, response);
        
        // 查询学生信息
        User student = userMapper.selectById(application.getStudentId());
        if (student != null) {
            response.setStudentName(student.getRealName());
        }
        
        return response;
    }
}
