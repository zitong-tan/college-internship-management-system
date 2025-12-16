package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师权限实体类
 */
@Data
@TableName("teacher_permission")
public class TeacherPermission {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long teacherId;
    
    private String managedColleges;
    
    private String managedMajors;
    
    private String permissions;
    
    private LocalDateTime updateTime;
}
