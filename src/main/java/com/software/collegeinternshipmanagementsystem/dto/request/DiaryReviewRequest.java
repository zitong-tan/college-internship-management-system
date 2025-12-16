package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 日志批阅请求DTO
 */
@Data
public class DiaryReviewRequest {
    
    private String teacherComment;
    
    @NotNull(message = "评分不能为空")
    @Min(value = 0, message = "评分不能小于0")
    @Max(value = 100, message = "评分不能大于100")
    private Integer score;
}
