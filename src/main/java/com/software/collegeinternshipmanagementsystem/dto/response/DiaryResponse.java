package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 实习日志响应DTO
 */
@Data
public class DiaryResponse {
    
    private Long id;
    
    private String diaryId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private String type;
    
    private LocalDate date;
    
    private String title;
    
    private String content;
    
    private String workContent;
    
    private String gains;
    
    private String problems;
    
    private List<String> attachments;
    
    private String status;
    
    private String teacherComment;
    
    private Integer score;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime reviewTime;
}
