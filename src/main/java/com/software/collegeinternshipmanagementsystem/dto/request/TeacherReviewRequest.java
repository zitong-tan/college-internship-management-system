package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 教师审核请求
 */
@Data
public class TeacherReviewRequest {
    
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;
    
    private String comment;
}
