package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 行业响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IndustryResponse {
    
    /**
     * 行业代码
     */
    private String code;
    
    /**
     * 行业名称
     */
    private String name;
}
