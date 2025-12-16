package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成果响应
 */
@Data
public class AchievementResponse {
    
    private Long id;
    
    private String achievementId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private String studentName;
    
    private String studentNo;
    
    private String college;
    
    private String major;
    
    private String title;
    
    private String summary;
    
    private Integer selfAttendance;
    
    private Integer selfAbility;
    
    private Integer selfAttitude;
    
    private Integer selfOverall;
    
    private String selfComment;
    
    private Integer processScore;
    
    private Integer achievementScore;
    
    private Integer finalScore;
    
    private String level;
    
    private String teacherComment;
    
    private String status;
    
    private Integer isExcellent;
    
    private String excellenceReason;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime evaluateTime;
    
    private List<DocumentInfo> documents;
    
    @Data
    public static class DocumentInfo {
        private Long id;
        private String type;
        private String typeName;
        private String name;
        private String url;
        private Long size;
        private LocalDateTime uploadTime;
    }
}
