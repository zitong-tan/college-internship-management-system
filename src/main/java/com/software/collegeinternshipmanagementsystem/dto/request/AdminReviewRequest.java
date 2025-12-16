package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员审核请求
 */
@Data
public class AdminReviewRequest {
    
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;
    
    private String comment;
}
