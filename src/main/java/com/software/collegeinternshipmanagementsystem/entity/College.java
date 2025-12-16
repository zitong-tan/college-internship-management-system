package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学院实体类
 */
@Data
@TableName("college")
public class College {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学院ID
     */
    private String collegeId;
    
    /**
     * 学院名称
     */
    private String collegeName;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
