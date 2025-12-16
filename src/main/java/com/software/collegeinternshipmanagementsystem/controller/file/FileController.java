package com.software.collegeinternshipmanagementsystem.controller.file;

import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.response.FileUploadResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UploadTokenResponse;
import com.software.collegeinternshipmanagementsystem.service.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传相关接口")
public class FileController {
    
    private final OssService ossService;
    
    /**
     * 获取上传凭证
     * 用于前端直传OSS
     */
    @GetMapping("/upload-token")
    @Operation(summary = "获取上传凭证", description = "获取OSS上传凭证，用于前端直传")
    public Result<UploadTokenResponse> getUploadToken(
            @Parameter(description = "文件类型", example = "application")
            @RequestParam(required = false, defaultValue = "common") String fileType) {
        
        log.info("获取上传凭证, fileType: {}", fileType);
        
        Map<String, String> tokenMap = ossService.getUploadToken(fileType);
        
        UploadTokenResponse response = UploadTokenResponse.builder()
                .accessKeyId(tokenMap.get("accessKeyId"))
                .policy(tokenMap.get("policy"))
                .signature(tokenMap.get("signature"))
                .dir(tokenMap.get("dir"))
                .host(tokenMap.get("host"))
                .expire(tokenMap.get("expire"))
                .build();
        
        return Result.success(response);
    }
    
    /**
     * 上传文件
     * 服务端上传方式
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "上传文件到OSS（服务端上传）")
    public Result<FileUploadResponse> uploadFile(
            @Parameter(description = "文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "文件类型", example = "application")
            @RequestParam(required = false, defaultValue = "common") String fileType) {
        
        log.info("上传文件, 原始文件名: {}, 文件大小: {}, 文件类型: {}", 
                file.getOriginalFilename(), file.getSize(), fileType);
        
        String fileUrl = ossService.uploadFile(file, fileType);
        
        FileUploadResponse response = FileUploadResponse.builder()
                .url(fileUrl)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .fileType(fileType)
                .build();
        
        log.info("文件上传成功, URL: {}", fileUrl);
        
        return Result.success(response);
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件", description = "从OSS删除文件")
    public Result<Boolean> deleteFile(
            @Parameter(description = "文件URL", required = true)
            @RequestParam String fileUrl) {
        
        log.info("删除文件, URL: {}", fileUrl);
        
        boolean success = ossService.deleteFile(fileUrl);
        
        return Result.success(success);
    }
    
    /**
     * 检查文件是否存在
     */
    @GetMapping("/exists")
    @Operation(summary = "检查文件是否存在", description = "检查OSS文件是否存在")
    public Result<Boolean> fileExists(
            @Parameter(description = "文件URL", required = true)
            @RequestParam String fileUrl) {
        
        log.info("检查文件是否存在, URL: {}", fileUrl);
        
        boolean exists = ossService.fileExists(fileUrl);
        
        return Result.success(exists);
    }
}
