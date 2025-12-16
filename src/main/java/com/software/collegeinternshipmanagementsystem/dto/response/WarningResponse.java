package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预警响应DTO
 */
@Data
public class WarningResponse {
    
    private Long id;
    
    private String warningId;
    
    private Long studentId;
    
    private String studentName;
    
    private Long applicationId;
    
    private String type;
    
    private String description;
    
    private String level;
    
    private String status;
    
    private Long handlerId;
    
    private String handlerName;
    
    private String handleComment;
    
    private LocalDateTime handleTime;
    
    private LocalDateTime createTime;
}
