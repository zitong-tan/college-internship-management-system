package com.software.collegeinternshipmanagementsystem.controller.statistics;

import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.ExportRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CollegeStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.DashboardResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.TrendDataResponse;
import com.software.collegeinternshipmanagementsystem.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取数据看板
     * GET /api/v1/statistics/dashboard
     */
    @GetMapping("/dashboard")
    public Result<DashboardResponse> getDashboard() {
        DashboardResponse dashboard = statisticsService.getDashboard();
        return Result.success(dashboard);
    }
    
    /**
     * 按学院统计
     * GET /api/v1/statistics/by-college
     * @param college 学院名称(可选)
     */
    @GetMapping("/by-college")
    public Result<List<CollegeStatisticsResponse>> getStatisticsByCollege(
            @RequestParam(required = false) String college) {
        List<CollegeStatisticsResponse> statistics = statisticsService.getStatisticsByCollege(college);
        return Result.success(statistics);
    }
    
    /**
     * 按专业统计
     * GET /api/v1/statistics/by-major
     * @param college 学院名称(可选)
     * @param major 专业名称(可选)
     */
    @GetMapping("/by-major")
    public Result<List<MajorStatisticsResponse>> getStatisticsByMajor(
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String major) {
        List<MajorStatisticsResponse> statistics = statisticsService.getStatisticsByMajor(college, major);
        return Result.success(statistics);
    }
    
    /**
     * 获取趋势数据
     * GET /api/v1/statistics/trend
     * @param startYear 开始年份(可选)
     * @param endYear 结束年份(可选)
     */
    @GetMapping("/trend")
    public Result<List<TrendDataResponse>> getTrendData(
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        List<TrendDataResponse> trendData = statisticsService.getTrendData(startYear, endYear);
        return Result.success(trendData);
    }
    
    /**
     * 导出报表
     * POST /api/v1/statistics/export
     * @param request 导出请求参数
     */
    @PostMapping("/export")
    public ResponseEntity<Resource> exportReport(@RequestBody ExportRequest request) {
        String filePath = statisticsService.exportReport(request);
        
        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        Resource resource = new FileSystemResource(file);
        
        // 设置文件名
        String fileName = file.getName();
        try {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            // ignore
        }
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
