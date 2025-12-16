package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实习成果实体类
 */
@Data
@TableName("achievement")
public class Achievement {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String achievementId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private String title;
    
    private String summary;
    
    private Integer selfAttendance;
    
    private Integer selfAbility;
    
    private Integer selfAttitude;
    
    private Integer selfOverall;
    
    private String selfComment;
    
    private Integer processScore;
    
    private Integer achievementScore;
    
    private Integer finalScore;
    
    private String level;
    
    private String teacherComment;
    
    private String status;
    
    private Integer isExcellent;
    
    private String excellenceReason;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime evaluateTime;
}
