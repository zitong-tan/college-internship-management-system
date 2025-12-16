package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

/**
 * 评价成果请求
 */
@Data
public class AchievementEvaluateRequest {
    
    private Integer processScore;
    
    private Integer achievementScore;
    
    private String teacherComment;
}
