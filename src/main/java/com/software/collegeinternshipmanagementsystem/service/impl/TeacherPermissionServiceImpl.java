package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.software.collegeinternshipmanagementsystem.dto.request.SetTeacherPermissionRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.TeacherPermissionResponse;
import com.software.collegeinternshipmanagementsystem.entity.TeacherPermission;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.TeacherPermissionMapper;
import com.software.collegeinternshipmanagementsystem.service.TeacherPermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 教师权限服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherPermissionServiceImpl implements TeacherPermissionService {

    private final TeacherPermissionMapper teacherPermissionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public TeacherPermissionResponse getTeacherPermission(Long teacherId) {
        LambdaQueryWrapper<TeacherPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TeacherPermission::getTeacherId, teacherId);
        
        TeacherPermission permission = teacherPermissionMapper.selectOne(queryWrapper);
        
        if (permission == null) {
            // 返回空权限
            return TeacherPermissionResponse.builder()
                    .teacherId(teacherId)
                    .managedColleges(new ArrayList<>())
                    .managedMajors(new ArrayList<>())
                    .permissions(new ArrayList<>())
                    .build();
        }
        
        return convertToResponse(permission);
    }

    @Override
    public TeacherPermissionResponse setTeacherPermission(SetTeacherPermissionRequest request) {
        LambdaQueryWrapper<TeacherPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TeacherPermission::getTeacherId, request.getTeacherId());
        
        TeacherPermission permission = teacherPermissionMapper.selectOne(queryWrapper);
        
        try {
            if (permission == null) {
                // 创建新权限
                permission = new TeacherPermission();
                permission.setTeacherId(request.getTeacherId());
                permission.setManagedColleges(objectMapper.writeValueAsString(request.getManagedColleges()));
                permission.setManagedMajors(objectMapper.writeValueAsString(request.getManagedMajors()));
                permission.setPermissions(objectMapper.writeValueAsString(request.getPermissions()));
                
                teacherPermissionMapper.insert(permission);
                log.info("Teacher permission created: teacherId={}", request.getTeacherId());
            } else {
                // 更新权限
                permission.setManagedColleges(objectMapper.writeValueAsString(request.getManagedColleges()));
                permission.setManagedMajors(objectMapper.writeValueAsString(request.getManagedMajors()));
                permission.setPermissions(objectMapper.writeValueAsString(request.getPermissions()));
                
                teacherPermissionMapper.updateById(permission);
                log.info("Teacher permission updated: teacherId={}", request.getTeacherId());
            }
            
            return convertToResponse(permission);
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize permission data", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private TeacherPermissionResponse convertToResponse(TeacherPermission permission) {
        try {
            List<String> managedColleges = objectMapper.readValue(
                    permission.getManagedColleges(), 
                    new TypeReference<List<String>>() {}
            );
            List<String> managedMajors = objectMapper.readValue(
                    permission.getManagedMajors(), 
                    new TypeReference<List<String>>() {}
            );
            List<String> permissions = objectMapper.readValue(
                    permission.getPermissions(), 
                    new TypeReference<List<String>>() {}
            );
            
            return TeacherPermissionResponse.builder()
                    .id(permission.getId())
                    .teacherId(permission.getTeacherId())
                    .managedColleges(managedColleges)
                    .managedMajors(managedMajors)
                    .permissions(permissions)
                    .updateTime(permission.getUpdateTime())
                    .build();
                    
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize permission data", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }
}
