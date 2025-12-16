package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 实习日志实体类
 */
@Data
@TableName("diary")
public class Diary {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String diaryId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private String type;
    
    private LocalDate date;
    
    private String title;
    
    private String content;
    
    private String workContent;
    
    private String gains;
    
    private String problems;
    
    private String attachments;
    
    private String status;
    
    private String teacherComment;
    
    private Integer score;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime reviewTime;
}
