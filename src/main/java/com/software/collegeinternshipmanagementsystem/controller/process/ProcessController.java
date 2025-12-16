package com.software.collegeinternshipmanagementsystem.controller.process;

import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.CheckinRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.DiaryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.DiaryReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.WarningHandleRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinListResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.DiaryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.WarningResponse;
import com.software.collegeinternshipmanagementsystem.service.CheckinService;
import com.software.collegeinternshipmanagementsystem.service.DiaryService;
import com.software.collegeinternshipmanagementsystem.service.WarningService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 实习过程管理控制器
 */
@RestController
@RequestMapping("/api/v1/process")
@RequiredArgsConstructor
public class ProcessController {
    
    private final CheckinService checkinService;
    private final DiaryService diaryService;
    private final WarningService warningService;
    
    /**
     * 提交打卡
     */
    @PostMapping("/checkin")
    public Result<CheckinResponse> submitCheckin(
            HttpServletRequest httpRequest,
            @Valid @RequestBody CheckinRequest request) {
        Long studentId = (Long) httpRequest.getAttribute("userId");
        CheckinResponse response = checkinService.submitCheckin(request, studentId);
        return Result.success(response);
    }
    
    /**
     * 获取打卡列表(含统计)
     */
    @GetMapping("/checkin/list")
    public Result<CheckinListResponse> getCheckinList(
            HttpServletRequest httpRequest,
            @RequestParam Long applicationId) {
        Long studentId = (Long) httpRequest.getAttribute("userId");
        CheckinListResponse response = checkinService.getCheckinList(applicationId, studentId);
        return Result.success(response);
    }
    
    /**
     * 提交日志
     */
    @PostMapping("/diary")
    public Result<DiaryResponse> submitDiary(
            HttpServletRequest httpRequest,
            @Valid @RequestBody DiaryRequest request) {
        Long studentId = (Long) httpRequest.getAttribute("userId");
        DiaryResponse response = diaryService.submitDiary(request, studentId);
        return Result.success(response);
    }
    
    /**
     * 获取日志列表
     */
    @GetMapping("/diary/list")
    public Result<List<DiaryResponse>> getDiaryList(
            HttpServletRequest httpRequest,
            @RequestParam(required = false) Long applicationId,
            @RequestParam(required = false) String status) {
        Long studentId = (Long) httpRequest.getAttribute("userId");
        List<DiaryResponse> response = diaryService.getDiaryList(applicationId, studentId, status);
        return Result.success(response);
    }
    
    /**
     * 获取日志详情
     */
    @GetMapping("/diary/{id}")
    public Result<DiaryResponse> getDiaryDetail(@PathVariable Long id) {
        DiaryResponse response = diaryService.getDiaryDetail(id);
        return Result.success(response);
    }
    
    /**
     * 批阅日志
     */
    @PostMapping("/diary/{id}/review")
    public Result<DiaryResponse> reviewDiary(
            HttpServletRequest httpRequest,
            @PathVariable Long id,
            @Valid @RequestBody DiaryReviewRequest request) {
        Long teacherId = (Long) httpRequest.getAttribute("userId");
        DiaryResponse response = diaryService.reviewDiary(id, request, teacherId);
        return Result.success(response);
    }
    
    /**
     * 获取预警列表
     */
    @GetMapping("/warnings")
    public Result<List<WarningResponse>> getWarningList(
            HttpServletRequest httpRequest,
            @RequestParam(required = false) String status) {
        Long teacherId = (Long) httpRequest.getAttribute("userId");
        List<WarningResponse> response = warningService.getWarningList(teacherId, status);
        return Result.success(response);
    }
    
    /**
     * 处理预警
     */
    @PostMapping("/warning/{id}/handle")
    public Result<WarningResponse> handleWarning(
            HttpServletRequest httpRequest,
            @PathVariable Long id,
            @RequestBody WarningHandleRequest request) {
        Long teacherId = (Long) httpRequest.getAttribute("userId");
        WarningResponse response = warningService.handleWarning(id, request, teacherId);
        return Result.success(response);
    }
}
