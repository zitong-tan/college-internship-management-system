package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 异常预警实体类
 */
@Data
@TableName("warning")
public class Warning {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String warningId;
    
    private Long studentId;
    
    private Long applicationId;
    
    private String type;
    
    private String description;
    
    private String level;
    
    private String status;
    
    private Long handlerId;
    
    private String handleComment;
    
    private LocalDateTime handleTime;
    
    private LocalDateTime createTime;
}
