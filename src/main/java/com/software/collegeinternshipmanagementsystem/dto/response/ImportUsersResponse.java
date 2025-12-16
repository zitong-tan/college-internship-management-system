package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量导入用户响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportUsersResponse {
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private List<String> failureReasons;
}
