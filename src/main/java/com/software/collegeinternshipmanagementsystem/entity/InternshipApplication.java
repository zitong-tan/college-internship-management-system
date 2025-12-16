package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 实习申报实体类
 */
@Data
@TableName("internship_application")
public class InternshipApplication {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String applicationId;
    
    private Long studentId;
    
    private String companyName;
    
    private String industry;
    
    private String companyAddress;
    
    private String contactPerson;
    
    private String contactPhone;
    
    private String position;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private String workContent;
    
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
