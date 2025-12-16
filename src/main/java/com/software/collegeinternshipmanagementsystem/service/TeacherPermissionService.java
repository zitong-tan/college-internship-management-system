package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.SetTeacherPermissionRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.TeacherPermissionResponse;

/**
 * 教师权限服务接口
 */
public interface TeacherPermissionService {
    
    /**
     * 获取教师权限
     *
     * @param teacherId 教师ID
     * @return 教师权限
     */
    TeacherPermissionResponse getTeacherPermission(Long teacherId);
    
    /**
     * 设置教师权限
     *
     * @param request 设置权限请求
     * @return 教师权限
     */
    TeacherPermissionResponse setTeacherPermission(SetTeacherPermissionRequest request);
}
