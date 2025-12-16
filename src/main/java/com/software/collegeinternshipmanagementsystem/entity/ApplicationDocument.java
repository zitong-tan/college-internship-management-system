package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 申报文档实体类
 */
@Data
@TableName("application_document")
public class ApplicationDocument {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long applicationId;
    
    private String type;
    
    private String typeName;
    
    private String name;
    
    private String url;
    
    private LocalDateTime uploadTime;
}
