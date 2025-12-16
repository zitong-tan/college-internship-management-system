package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

/**
 * 分页请求基类
 */
@Data
public class PageRequest {
    
    /**
     * 当前页码，默认第1页
     */
    private Long current = 1L;
    
    /**
     * 每页大小，默认10条
     */
    private Long size = 10L;
    
    /**
     * 排序字段
     */
    private String sortField;
    
    /**
     * 排序方式：asc/desc
     */
    private String sortOrder;
}
