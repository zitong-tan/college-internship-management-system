package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业实体类
 */
@Data
@TableName("major")
public class Major {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 专业ID
     */
    private String majorId;
    
    /**
     * 专业名称
     */
    private String majorName;
    
    /**
     * 学院ID
     */
    private String collegeId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
