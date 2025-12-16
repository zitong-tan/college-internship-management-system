package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NotificationQueryRequest extends PageRequest {
    
    private String type;
    
    private String status;
}
