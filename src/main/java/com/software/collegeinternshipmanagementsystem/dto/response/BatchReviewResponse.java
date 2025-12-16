package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量审核响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchReviewResponse {
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private Integer totalCount;
}
