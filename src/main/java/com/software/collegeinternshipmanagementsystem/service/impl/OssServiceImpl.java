package com.software.collegeinternshipmanagementsystem.service.impl;

import cn.hutool.core.date.DateUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.MatchMode;
import com.aliyun.oss.model.PolicyConditions;
import com.software.collegeinternshipmanagementsystem.config.OssProperties;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.service.OssService;
import com.software.collegeinternshipmanagementsystem.util.OssUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * OSS文件服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {
    
    private final OSS ossClient;
    private final OssProperties ossConfig;
    
    /**
     * 获取上传凭证
     * 生成前端直传OSS所需的签名和策略
     */
    @Override
    public Map<String, String> getUploadToken(String fileType) {
        try {
            // 设置上传策略
            PolicyConditions policyConditions = new PolicyConditions();
            
            // 设置上传文件大小限制 (50MB)
            policyConditions.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 50 * 1024 * 1024);
            
            // 设置上传目录
            String dir = fileType + "/" + DateUtil.format(new Date(), "yyyyMMdd") + "/";
            policyConditions.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, dir);
            
            // 设置过期时间 (1小时)
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
            
            // 生成PostPolicy
            String postPolicy = ossClient.generatePostPolicy(expiration, policyConditions);
            byte[] binaryData = postPolicy.getBytes(StandardCharsets.UTF_8);
            String encodedPolicy = BinaryUtil.toBase64String(binaryData);
            
            // 生成签名
            String postSignature = ossClient.calculatePostSignature(postPolicy);
            
            // 返回上传凭证
            Map<String, String> result = new HashMap<>();
            result.put("accessKeyId", ossConfig.getAccessKeyId());
            result.put("policy", encodedPolicy);
            result.put("signature", postSignature);
            result.put("dir", dir);
            result.put("host", "https://" + ossConfig.getBucketName() + "." + ossConfig.getEndpoint());
            result.put("expire", String.valueOf(expiration.getTime() / 1000));
            
            log.info("生成上传凭证成功, fileType: {}, dir: {}", fileType, dir);
            return result;
            
        } catch (Exception e) {
            log.error("生成上传凭证失败", e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }
    
    /**
     * 上传文件到OSS
     */
    @Override
    public String uploadFile(MultipartFile file, String fileType) {
        // 验证文件
        validateFile(file);
        
        try {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            
            // 生成文件路径
            String filePath = OssUtil.generateFilePath(originalFilename, fileType);
            
            // 上传文件
            InputStream inputStream = file.getInputStream();
            ossClient.putObject(ossConfig.getBucketName(), filePath, inputStream);
            
            // 生成文件URL
            String fileUrl = ossConfig.getUrlPrefix() + filePath;
            
            log.info("文件上传成功, 原始文件名: {}, 存储路径: {}, URL: {}", 
                    originalFilename, filePath, fileUrl);
            
            return fileUrl;
            
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }
    
    /**
     * 删除OSS文件
     */
    @Override
    public boolean deleteFile(String fileUrl) {
        try {
            // 从URL中提取文件路径
            String filePath = extractFilePathFromUrl(fileUrl);
            
            // 删除文件
            ossClient.deleteObject(ossConfig.getBucketName(), filePath);
            
            log.info("文件删除成功, URL: {}, 路径: {}", fileUrl, filePath);
            return true;
            
        } catch (Exception e) {
            log.error("文件删除失败, URL: {}", fileUrl, e);
            return false;
        }
    }
    
    /**
     * 检查文件是否存在
     */
    @Override
    public boolean fileExists(String fileUrl) {
        try {
            String filePath = extractFilePathFromUrl(fileUrl);
            return ossClient.doesObjectExist(ossConfig.getBucketName(), filePath);
        } catch (Exception e) {
            log.error("检查文件是否存在失败, URL: {}", fileUrl, e);
            return false;
        }
    }
    
    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "文件不能为空");
        }
        
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "文件名不能为空");
        }
        
        // 验证文件格式
        if (!OssUtil.isSupportedFormat(originalFilename)) {
            throw new BusinessException(ErrorCode.FILE_FORMAT_UNSUPPORTED);
        }
        
        // 验证文件大小
        if (OssUtil.isFileSizeExceeded(file.getSize())) {
            throw new BusinessException(ErrorCode.FILE_SIZE_EXCEEDED);
        }
    }
    
    /**
     * 从URL中提取文件路径
     */
    private String extractFilePathFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "文件URL不能为空");
        }
        
        // 移除URL前缀
        String prefix = ossConfig.getUrlPrefix();
        if (fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length());
        }
        
        // 如果URL不包含前缀，尝试从域名后提取路径
        int domainEndIndex = fileUrl.indexOf(".com/");
        if (domainEndIndex != -1) {
            return fileUrl.substring(domainEndIndex + 5);
        }
        
        // 如果都不匹配，直接返回原URL
        return fileUrl;
    }
}
