package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

/**
 * 导出请求DTO
 */
@Data
public class ExportRequest {
    
    /**
     * 导出类型: application(申报), achievement(成果), statistics(统计)
     */
    private String type;
    
    /**
     * 学院(可选)
     */
    private String college;
    
    /**
     * 专业(可选)
     */
    private String major;
    
    /**
     * 状态(可选)
     */
    private String status;
    
    /**
     * 开始年份(可选)
     */
    private Integer startYear;
    
    /**
     * 结束年份(可选)
     */
    private Integer endYear;
}
