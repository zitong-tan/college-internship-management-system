package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量审核请求
 */
@Data
public class BatchReviewRequest {
    
    @NotEmpty(message = "申报ID列表不能为空")
    private List<Long> applicationIds;
    
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;
    
    private String comment;
}
