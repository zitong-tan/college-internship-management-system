package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专业统计响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MajorStatisticsResponse {
    
    /**
     * 学院名称
     */
    private String collegeName;
    
    /**
     * 专业名称
     */
    private String majorName;
    
    /**
     * 申报总数
     */
    private Long totalApplications;
    
    /**
     * 通过数
     */
    private Long approvedCount;
    
    /**
     * 进行中数
     */
    private Long ongoingCount;
    
    /**
     * 已完成数
     */
    private Long completedCount;
    
    /**
     * 成果总数
     */
    private Long totalAchievements;
    
    /**
     * 优秀成果数
     */
    private Long excellentCount;
    
    /**
     * 平均成绩
     */
    private Double averageScore;
    
    /**
     * 通过率
     */
    private Double approvalRate;
}
