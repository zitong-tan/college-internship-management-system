package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.ExportRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CollegeStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.DashboardResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.TrendDataResponse;

import java.util.List;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取数据看板
     */
    DashboardResponse getDashboard();
    
    /**
     * 按学院统计
     */
    List<CollegeStatisticsResponse> getStatisticsByCollege(String college);
    
    /**
     * 按专业统计
     */
    List<MajorStatisticsResponse> getStatisticsByMajor(String college, String major);
    
    /**
     * 获取趋势数据
     */
    List<TrendDataResponse> getTrendData(Integer startYear, Integer endYear);
    
    /**
     * 导出报表
     */
    String exportReport(ExportRequest request);
}
