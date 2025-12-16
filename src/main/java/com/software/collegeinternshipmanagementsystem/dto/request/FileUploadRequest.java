package com.software.collegeinternshipmanagementsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 文件上传请求DTO
 */
@Data
@Schema(description = "文件上传请求")
public class FileUploadRequest {
    
    @Schema(description = "文件类型", example = "application")
    @NotBlank(message = "文件类型不能为空")
    private String fileType;
}
