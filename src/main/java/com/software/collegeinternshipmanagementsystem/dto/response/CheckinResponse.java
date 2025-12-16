package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 打卡响应DTO
 */
@Data
public class CheckinResponse {
    
    private Long id;
    
    private String checkinId;
    
    private Long applicationId;
    
    private Long studentId;
    
    private LocalDateTime checkinTime;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String address;
    
    private List<String> photos;
    
    private String status;
    
    private String remark;
    
    private LocalDateTime createTime;
}
