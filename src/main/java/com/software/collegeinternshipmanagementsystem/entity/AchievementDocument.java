package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成果文档实体类
 */
@Data
@TableName("achievement_document")
public class AchievementDocument {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long achievementId;
    
    private String type;
    
    private String typeName;
    
    private String name;
    
    private String url;
    
    private Long size;
    
    private LocalDateTime uploadTime;
}
