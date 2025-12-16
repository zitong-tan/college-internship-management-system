package com.software.collegeinternshipmanagementsystem.service.impl;

import com.alibaba.excel.EasyExcel;
import com.software.collegeinternshipmanagementsystem.dto.excel.AchievementExportDTO;
import com.software.collegeinternshipmanagementsystem.dto.excel.ApplicationExportDTO;
import com.software.collegeinternshipmanagementsystem.dto.excel.StatisticsExportDTO;
import com.software.collegeinternshipmanagementsystem.dto.request.ExportRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CollegeStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.DashboardResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.TrendDataResponse;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.StatisticsMapper;
import com.software.collegeinternshipmanagementsystem.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计服务实现类
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final StatisticsMapper statisticsMapper;
    
    @Override
    public DashboardResponse getDashboard() {
        DashboardResponse response = new DashboardResponse();
        
        // 基础统计数据
        response.setTotalApplications(statisticsMapper.countTotalApplications());
        response.setPendingReview(statisticsMapper.countPendingReview());
        response.setApproved(statisticsMapper.countApproved());
        response.setRejected(statisticsMapper.countRejected());
        response.setOngoing(statisticsMapper.countOngoing());
        response.setCompleted(statisticsMapper.countCompleted());
        response.setTotalAchievements(statisticsMapper.countTotalAchievements());
        response.setExcellentAchievements(statisticsMapper.countExcellentAchievements());
        
        // 状态分布
        List<Map<String, Object>> statusDistribution = statisticsMapper.getStatusDistribution();
        Map<String, Long> statusMap = statusDistribution.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("status"),
                        m -> ((Number) m.get("count")).longValue()
                ));
        response.setStatusDistribution(statusMap);
        
        // 成绩分布
        List<Map<String, Object>> scoreDistribution = statisticsMapper.getScoreDistribution();
        Map<String, Long> scoreMap = scoreDistribution.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("level"),
                        m -> ((Number) m.get("count")).longValue()
                ));
        response.setScoreDistribution(scoreMap);
        
        // 平均成绩
        Double averageScore = statisticsMapper.getAverageScore();
        response.setAverageScore(averageScore != null ? averageScore : 0.0);
        
        return response;
    }
    
    @Override
    public List<CollegeStatisticsResponse> getStatisticsByCollege(String college) {
        List<CollegeStatisticsResponse> statistics = statisticsMapper.getCollegeStatistics(college);
        
        // 计算通过率
        statistics.forEach(stat -> {
            if (stat.getTotalApplications() > 0) {
                double rate = (stat.getApprovedCount() * 100.0) / stat.getTotalApplications();
                stat.setApprovalRate(Math.round(rate * 100.0) / 100.0);
            } else {
                stat.setApprovalRate(0.0);
            }
            
            // 处理null值
            if (stat.getAverageScore() == null) {
                stat.setAverageScore(0.0);
            }
        });
        
        return statistics;
    }
    
    @Override
    public List<MajorStatisticsResponse> getStatisticsByMajor(String college, String major) {
        List<MajorStatisticsResponse> statistics = statisticsMapper.getMajorStatistics(college, major);
        
        // 计算通过率
        statistics.forEach(stat -> {
            if (stat.getTotalApplications() > 0) {
                double rate = (stat.getApprovedCount() * 100.0) / stat.getTotalApplications();
                stat.setApprovalRate(Math.round(rate * 100.0) / 100.0);
            } else {
                stat.setApprovalRate(0.0);
            }
            
            // 处理null值
            if (stat.getAverageScore() == null) {
                stat.setAverageScore(0.0);
            }
        });
        
        return statistics;
    }
    
    @Override
    public List<TrendDataResponse> getTrendData(Integer startYear, Integer endYear) {
        List<TrendDataResponse> trendData = statisticsMapper.getTrendData(startYear, endYear);
        
        // 计算通过率并处理null值
        trendData.forEach(data -> {
            if (data.getTotalApplications() > 0) {
                double rate = (data.getApprovedCount() * 100.0) / data.getTotalApplications();
                data.setApprovalRate(Math.round(rate * 100.0) / 100.0);
            } else {
                data.setApprovalRate(0.0);
            }
            
            // 处理null值
            if (data.getAverageScore() == null) {
                data.setAverageScore(0.0);
            }
            
            // 转换年份为字符串
            if (data.getYear() == null) {
                data.setYear("未知");
            }
        });
        
        return trendData;
    }
    
    @Override
    public String exportReport(ExportRequest request) {
        String type = request.getType();
        if (type == null || type.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "导出类型不能为空");
        }
        
        // 生成文件名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = type + "_" + timestamp + ".xlsx";
        String filePath = System.getProperty("java.io.tmpdir") + File.separator + fileName;
        
        try {
            switch (type) {
                case "application":
                    exportApplications(filePath, request);
                    break;
                case "achievement":
                    exportAchievements(filePath, request);
                    break;
                case "statistics":
                    exportStatistics(filePath, request);
                    break;
                default:
                    throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "不支持的导出类型: " + type);
            }
            
            return filePath;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "导出失败: " + e.getMessage());
        }
    }
    
    /**
     * 导出申报数据
     */
    private void exportApplications(String filePath, ExportRequest request) {
        List<Map<String, Object>> data = statisticsMapper.getApplicationExportData(
                request.getCollege(), request.getMajor(), request.getStatus());
        
        List<ApplicationExportDTO> exportData = data.stream().map(map -> {
            ApplicationExportDTO dto = new ApplicationExportDTO();
            dto.setApplicationId((String) map.get("application_id"));
            dto.setStudentName((String) map.get("studentName"));
            dto.setStudentId((String) map.get("student_id"));
            dto.setCollege((String) map.get("college"));
            dto.setMajor((String) map.get("major"));
            dto.setCompanyName((String) map.get("company_name"));
            dto.setIndustry((String) map.get("industry"));
            dto.setPosition((String) map.get("position"));
            dto.setStartDate(map.get("start_date") != null ? map.get("start_date").toString() : "");
            dto.setEndDate(map.get("end_date") != null ? map.get("end_date").toString() : "");
            dto.setStatus(getStatusText((String) map.get("status")));
            dto.setCreateTime(map.get("create_time") != null ? map.get("create_time").toString() : "");
            return dto;
        }).collect(Collectors.toList());
        
        EasyExcel.write(filePath, ApplicationExportDTO.class)
                .sheet("实习申报数据")
                .doWrite(exportData);
    }
    
    /**
     * 导出成果数据
     */
    private void exportAchievements(String filePath, ExportRequest request) {
        List<Map<String, Object>> data = statisticsMapper.getAchievementExportData(
                request.getCollege(), request.getMajor());
        
        List<AchievementExportDTO> exportData = data.stream().map(map -> {
            AchievementExportDTO dto = new AchievementExportDTO();
            dto.setAchievementId((String) map.get("achievement_id"));
            dto.setStudentName((String) map.get("studentName"));
            dto.setStudentId((String) map.get("student_id"));
            dto.setCollege((String) map.get("college"));
            dto.setMajor((String) map.get("major"));
            dto.setTitle((String) map.get("title"));
            dto.setProcessScore(map.get("process_score") != null ? ((Number) map.get("process_score")).intValue() : null);
            dto.setAchievementScore(map.get("achievement_score") != null ? ((Number) map.get("achievement_score")).intValue() : null);
            dto.setFinalScore(map.get("final_score") != null ? ((Number) map.get("final_score")).intValue() : null);
            dto.setLevel((String) map.get("level"));
            dto.setIsExcellent(map.get("is_excellent") != null && ((Number) map.get("is_excellent")).intValue() == 1 ? "是" : "否");
            dto.setSubmitTime(map.get("submit_time") != null ? map.get("submit_time").toString() : "");
            dto.setEvaluateTime(map.get("evaluate_time") != null ? map.get("evaluate_time").toString() : "");
            return dto;
        }).collect(Collectors.toList());
        
        EasyExcel.write(filePath, AchievementExportDTO.class)
                .sheet("实习成果数据")
                .doWrite(exportData);
    }
    
    /**
     * 导出统计数据
     */
    private void exportStatistics(String filePath, ExportRequest request) {
        List<MajorStatisticsResponse> statistics = getStatisticsByMajor(request.getCollege(), request.getMajor());
        
        List<StatisticsExportDTO> exportData = statistics.stream().map(stat -> {
            StatisticsExportDTO dto = new StatisticsExportDTO();
            dto.setCollegeName(stat.getCollegeName());
            dto.setMajorName(stat.getMajorName());
            dto.setTotalApplications(stat.getTotalApplications());
            dto.setApprovedCount(stat.getApprovedCount());
            dto.setOngoingCount(stat.getOngoingCount());
            dto.setCompletedCount(stat.getCompletedCount());
            dto.setTotalAchievements(stat.getTotalAchievements());
            dto.setExcellentCount(stat.getExcellentCount());
            dto.setAverageScore(stat.getAverageScore());
            dto.setApprovalRate(stat.getApprovalRate());
            return dto;
        }).collect(Collectors.toList());
        
        EasyExcel.write(filePath, StatisticsExportDTO.class)
                .sheet("统计数据")
                .doWrite(exportData);
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "draft": return "草稿";
            case "pending_teacher_review": return "待教师审核";
            case "pending_admin_review": return "待管理员审核";
            case "approved": return "已通过";
            case "teacher_rejected": return "教师已拒绝";
            case "admin_rejected": return "管理员已拒绝";
            case "cancelled": return "已取消";
            default: return status;
        }
    }
}
