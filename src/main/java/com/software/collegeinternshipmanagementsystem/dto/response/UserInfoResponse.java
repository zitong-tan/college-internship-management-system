package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

/**
 * 用户信息响应DTO
 */
@Data
public class UserInfoResponse {
    
    private Long id;
    
    private String username;
    
    private String realName;
    
    private String role;
    
    private String studentId;
    
    private String teacherId;
    
    private String college;
    
    private String major;
    
    private String grade;
    
    private String className;
    
    private String email;
    
    private String phone;
    
    private String avatar;
    
    private String status;
}
