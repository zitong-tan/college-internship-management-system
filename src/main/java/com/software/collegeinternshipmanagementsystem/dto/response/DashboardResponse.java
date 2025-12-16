package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 数据看板响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    
    /**
     * 总申报数
     */
    private Long totalApplications;
    
    /**
     * 待审核数
     */
    private Long pendingReview;
    
    /**
     * 已通过数
     */
    private Long approved;
    
    /**
     * 已拒绝数
     */
    private Long rejected;
    
    /**
     * 进行中实习数
     */
    private Long ongoing;
    
    /**
     * 已完成实习数
     */
    private Long completed;
    
    /**
     * 总成果数
     */
    private Long totalAchievements;
    
    /**
     * 优秀成果数
     */
    private Long excellentAchievements;
    
    /**
     * 状态分布 (status -> count)
     */
    private Map<String, Long> statusDistribution;
    
    /**
     * 成绩分布 (level -> count)
     */
    private Map<String, Long> scoreDistribution;
    
    /**
     * 平均成绩
     */
    private Double averageScore;
}
