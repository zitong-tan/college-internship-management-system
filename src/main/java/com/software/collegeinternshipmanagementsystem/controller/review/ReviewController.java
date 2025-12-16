package com.software.collegeinternshipmanagementsystem.controller.review;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.AdminReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.BatchReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.TeacherReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.BatchReviewResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;
import com.software.collegeinternshipmanagementsystem.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 审核管理控制器
 */
@Tag(name = "审核管理", description = "实习申报审核相关接口")
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {
    
    private final ReviewService reviewService;
    
    /**
     * 获取待审核申报列表
     */
    @Operation(summary = "获取待审核申报列表", description = "根据用户角色获取待审核的申报列表")
    @GetMapping("/applications")
    public Result<PageResult<InternshipApplicationResponse>> getPendingApplications(
            @Valid PageRequest pageRequest,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        
        PageResult<InternshipApplicationResponse> result = reviewService.getPendingApplications(pageRequest, userId, role);
        return Result.success(result);
    }
    
    /**
     * 教师审核
     */
    @Operation(summary = "教师审核", description = "教师对实习申报进行审核")
    @PostMapping("/application/{id}/teacher-review")
    public Result<Void> teacherReview(
            @PathVariable Long id,
            @Valid @RequestBody TeacherReviewRequest reviewRequest,
            HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        String reviewerName = (String) request.getAttribute("realName");
        
        reviewService.teacherReview(id, reviewRequest, reviewerId, reviewerName);
        return Result.success();
    }
    
    /**
     * 管理员审核
     */
    @Operation(summary = "管理员审核", description = "管理员对实习申报进行审核")
    @PostMapping("/application/{id}/admin-review")
    public Result<Void> adminReview(
            @PathVariable Long id,
            @Valid @RequestBody AdminReviewRequest reviewRequest,
            HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        String reviewerName = (String) request.getAttribute("realName");
        
        reviewService.adminReview(id, reviewRequest, reviewerId, reviewerName);
        return Result.success();
    }
    
    /**
     * 批量审核
     */
    @Operation(summary = "批量审核", description = "批量审核多个实习申报")
    @PostMapping("/applications/batch")
    public Result<BatchReviewResponse> batchReview(
            @Valid @RequestBody BatchReviewRequest reviewRequest,
            HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        String reviewerName = (String) request.getAttribute("realName");
        String role = (String) request.getAttribute("role");
        
        BatchReviewResponse response = reviewService.batchReview(reviewRequest, reviewerId, reviewerName, role);
        return Result.success(response);
    }
}
