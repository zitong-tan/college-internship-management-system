package com.software.collegeinternshipmanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 打卡记录实体类
 */
@Data
@TableName("checkin")
public class Checkin {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String checkinId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private LocalDateTime checkinTime;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String address;
    
    private String photos;
    
    private String status;
    
    private String remark;
    
    private LocalDateTime createTime;
}
