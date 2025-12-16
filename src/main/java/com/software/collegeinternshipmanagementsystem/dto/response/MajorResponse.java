package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专业响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MajorResponse {
    
    /**
     * 专业ID
     */
    private String majorId;
    
    /**
     * 专业名称
     */
    private String majorName;
    
    /**
     * 学院ID
     */
    private String collegeId;
    
    /**
     * 学院名称
     */
    private String collegeName;
}
