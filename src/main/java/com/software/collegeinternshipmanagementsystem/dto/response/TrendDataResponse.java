package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 趋势数据响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendDataResponse {
    
    /**
     * 年份
     */
    private String year;
    
    /**
     * 申报总数
     */
    private Long totalApplications;
    
    /**
     * 通过数
     */
    private Long approvedCount;
    
    /**
     * 完成数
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
