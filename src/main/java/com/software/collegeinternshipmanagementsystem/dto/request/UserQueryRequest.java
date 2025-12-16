package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryRequest extends PageRequest {
    
    private String username;
    
    private String realName;
    
    private String role;
    
    private String college;
    
    private String major;
    
    private String status;
}
