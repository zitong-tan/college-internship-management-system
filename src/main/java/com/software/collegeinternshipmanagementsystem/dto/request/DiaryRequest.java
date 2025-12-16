package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 实习日志请求DTO
 */
@Data
public class DiaryRequest {
    
    @NotNull(message = "申报ID不能为空")
    private Long applicationId;
    
    @NotBlank(message = "日志类型不能为空")
    private String type; // daily/weekly/monthly
    
    @NotNull(message = "日期不能为空")
    private LocalDate date;
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    private String content;
    
    private String workContent;
    
    private String gains;
    
    private String problems;
    
    private List<String> attachments;
}
