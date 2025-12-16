package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 打卡请求DTO
 */
@Data
public class CheckinRequest {
    
    @NotNull(message = "申报ID不能为空")
    private Long applicationId;
    
    @NotNull(message = "打卡时间不能为空")
    private LocalDateTime checkinTime;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String address;
    
    private List<String> photos;
    
    private String remark;
}
