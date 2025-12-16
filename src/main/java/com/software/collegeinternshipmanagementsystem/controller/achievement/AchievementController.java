package com.software.collegeinternshipmanagementsystem.controller.achievement;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementEvaluateRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementExcellenceRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementSubmitRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.AchievementResponse;
import com.software.collegeinternshipmanagementsystem.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 实习成果控制器
 */
@Tag(name = "实习成果管理", description = "实习成果的提交、查询、评价和优秀成果库管理接口")
@RestController
@RequestMapping("/api/v1/achievement")
@RequiredArgsConstructor
public class AchievementController {
    
    private final AchievementService achievementService;
    
    /**
     * 提交成果
     */
    @Operation(summary = "提交成果", description = "学生提交实习成果材料")
    @PostMapping("/submit")
    public Result<AchievementResponse> submitAchievement(
            HttpServletRequest request,
            @Valid @RequestBody AchievementSubmitRequest submitRequest) {
        Long userId = (Long) request.getAttribute("userId");
        AchievementResponse response = achievementService.submitAchievement(submitRequest, userId);
        return Result.success(response);
    }
    
    /**
     * 获取成果详情
     */
    @Operation(summary = "获取成果详情", description = "根据ID获取实习成果的详细信息")
    @GetMapping("/{id}")
    public Result<AchievementResponse> getAchievementById(@PathVariable Long id) {
        AchievementResponse response = achievementService.getAchievementById(id);
        return Result.success(response);
    }
    
    /**
     * 获取成果列表
     */
    @Operation(summary = "获取成果列表", description = "分页获取实习成果列表，支持按学生和状态过滤")
    @GetMapping("/list")
    public Result<PageResult<AchievementResponse>> getAchievementList(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String status) {
        PageResult<AchievementResponse> result = achievementService.getAchievementList(pageRequest, studentId, status);
        return Result.success(result);
    }
    
    /**
     * 评价成果
     */
    @Operation(summary = "评价成果", description = "教师评价学生的实习成果")
    @PostMapping("/{id}/evaluate")
    public Result<AchievementResponse> evaluateAchievement(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody AchievementEvaluateRequest evaluateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        AchievementResponse response = achievementService.evaluateAchievement(id, evaluateRequest, userId);
        return Result.success(response);
    }
    
    /**
     * 加入优秀成果库
     */
    @Operation(summary = "加入优秀成果库", description = "管理员将优秀成果加入成果库")
    @PostMapping("/{id}/excellence")
    public Result<AchievementResponse> addToExcellence(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody AchievementExcellenceRequest excellenceRequest) {
        Long userId = (Long) request.getAttribute("userId");
        AchievementResponse response = achievementService.addToExcellence(id, excellenceRequest, userId);
        return Result.success(response);
    }
    
    /**
     * 获取优秀成果库列表
     */
    @Operation(summary = "获取优秀成果库列表", description = "分页获取优秀成果库，支持按学院、专业、年份过滤")
    @GetMapping("/excellence/list")
    public Result<PageResult<AchievementResponse>> getExcellenceList(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String year) {
        PageResult<AchievementResponse> result = achievementService.getExcellenceList(pageRequest, college, major, year);
        return Result.success(result);
    }
}
