package com.software.collegeinternshipmanagementsystem.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传凭证响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "上传凭证响应")
public class UploadTokenResponse {
    
    @Schema(description = "访问密钥ID")
    private String accessKeyId;
    
    @Schema(description = "上传策略")
    private String policy;
    
    @Schema(description = "签名")
    private String signature;
    
    @Schema(description = "上传目录")
    private String dir;
    
    @Schema(description = "OSS主机地址")
    private String host;
    
    @Schema(description = "过期时间(秒)")
    private String expire;
}
