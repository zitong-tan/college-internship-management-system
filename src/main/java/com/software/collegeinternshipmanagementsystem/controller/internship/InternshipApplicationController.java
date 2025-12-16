package com.software.collegeinternshipmanagementsystem.controller.internship;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.InternshipApplicationRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;
import com.software.collegeinternshipmanagementsystem.service.InternshipApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 实习申报控制器
 */
@Tag(name = "实习申报管理", description = "实习申报的创建、查询、修改和撤销接口")
@RestController
@RequestMapping("/api/v1/internship")
@RequiredArgsConstructor
public class InternshipApplicationController {
    
    private final InternshipApplicationService applicationService;
    
    /**
     * 创建实习申报
     */
    @Operation(summary = "创建实习申报", description = "学生创建新的实习申报")
    @PostMapping("/application")
    public Result<InternshipApplicationResponse> createApplication(
            HttpServletRequest request,
            @Valid @RequestBody InternshipApplicationRequest applicationRequest) {
        Long userId = (Long) request.getAttribute("userId");
        InternshipApplicationResponse response = applicationService.createApplication(applicationRequest, userId);
        return Result.success(response);
    }
    
    /**
     * 获取申报详情
     */
    @Operation(summary = "获取申报详情", description = "根据ID获取实习申报的详细信息")
    @GetMapping("/application/{id}")
    public Result<InternshipApplicationResponse> getApplicationById(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        InternshipApplicationResponse response = applicationService.getApplicationById(id, userId);
        return Result.success(response);
    }
    
    /**
     * 获取申报列表
     */
    @Operation(summary = "获取申报列表", description = "分页获取当前学生的实习申报列表")
    @GetMapping("/application/list")
    public Result<PageResult<InternshipApplicationResponse>> getApplicationList(
            HttpServletRequest request,
            @Valid PageRequest pageRequest) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<InternshipApplicationResponse> result = applicationService.getApplicationList(pageRequest, userId);
        return Result.success(result);
    }
    
    /**
     * 修改申报
     */
    @Operation(summary = "修改申报", description = "修改实习申报信息（仅草稿或被拒绝状态可修改）")
    @PutMapping("/application/{id}")
    public Result<InternshipApplicationResponse> updateApplication(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody InternshipApplicationRequest applicationRequest) {
        Long userId = (Long) request.getAttribute("userId");
        InternshipApplicationResponse response = applicationService.updateApplication(id, applicationRequest, userId);
        return Result.success(response);
    }
    
    /**
     * 撤销申报
     */
    @Operation(summary = "撤销申报", description = "撤销实习申报")
    @DeleteMapping("/application/{id}")
    public Result<Void> cancelApplication(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        applicationService.cancelApplication(id, userId);
        return Result.success();
    }
}
