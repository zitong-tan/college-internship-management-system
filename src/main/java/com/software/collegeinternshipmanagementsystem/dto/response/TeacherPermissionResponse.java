package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师权限响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherPermissionResponse {
    
    private Long id;
    
    private Long teacherId;
    
    private List<String> managedColleges;
    
    private List<String> managedMajors;
    
    private List<String> permissions;
    
    private LocalDateTime updateTime;
}
