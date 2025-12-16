package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 实习申报响应DTO
 */
@Data
public class InternshipApplicationResponse {
    
    private Long id;
    
    private String applicationId;
    
    private Long studentId;
    
    private String studentName;
    
    private String companyName;
    
    private String industry;
    
    private String companyAddress;
    
    private String contactPerson;
    
    private String contactPhone;
    
    private String position;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private String workContent;
    
    private String status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private List<DocumentInfo> documents;
    
    @Data
    public static class DocumentInfo {
        private Long id;
        private String type;
        private String typeName;
        private String name;
        private String url;
        private LocalDateTime uploadTime;
    }
}
