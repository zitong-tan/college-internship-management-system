package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

import java.util.List;

/**
 * 提交成果请求
 */
@Data
public class AchievementSubmitRequest {
    
    private Long applicationId;
    
    private String title;
    
    private String summary;
    
    private Integer selfAttendance;
    
    private Integer selfAbility;
    
    private Integer selfAttitude;
    
    private Integer selfOverall;
    
    private String selfComment;
    
    private List<DocumentInfo> documents;
    
    @Data
    public static class DocumentInfo {
        private String type;
        private String typeName;
        private String name;
        private String url;
        private Long size;
    }
}
