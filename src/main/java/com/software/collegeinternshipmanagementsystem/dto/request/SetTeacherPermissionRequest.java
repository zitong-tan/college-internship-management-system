package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 设置教师权限请求
 */
@Data
public class SetTeacherPermissionRequest {
    
    @NotNull(message = "教师ID不能为空")
    private Long teacherId;
    
    private List<String> managedColleges;
    
    private List<String> managedMajors;
    
    private List<String> permissions;
}
