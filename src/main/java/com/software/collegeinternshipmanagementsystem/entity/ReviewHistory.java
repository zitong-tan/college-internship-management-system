package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审核历史实体类
 */
@Data
@TableName("review_history")
public class ReviewHistory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long applicationId;
    
    private Long reviewerId;
    
    private String reviewerName;
    
    private String role;
    
    private String action;
    
    private String comment;
    
    private LocalDateTime createTime;
}
