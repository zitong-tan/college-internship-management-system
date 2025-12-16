package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 创建用户请求
 */
@Data
public class CreateUserRequest {
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "student|teacher|admin", message = "角色必须是 student、teacher 或 admin")
    private String role;
    
    private String studentId;
    
    private String teacherId;
    
    private String college;
    
    private String major;
    
    private String grade;
    
    private String className;
    
    private String email;
    
    private String phone;
}
