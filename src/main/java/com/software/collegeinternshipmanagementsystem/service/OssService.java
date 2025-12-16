package com.software.collegeinternshipmanagementsystem.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * OSS文件服务接口
 */
public interface OssService {
    
    /**
     * 获取上传凭证
     * 用于前端直传OSS
     * 
     * @param fileType 文件类型
     * @return 上传凭证信息
     */
    Map<String, String> getUploadToken(String fileType);
    
    /**
     * 上传文件到OSS
     * 
     * @param file 文件
     * @param fileType 文件类型
     * @return 文件URL
     */
    String uploadFile(MultipartFile file, String fileType);
    
    /**
     * 删除OSS文件
     * 
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    boolean deleteFile(String fileUrl);
    
    /**
     * 检查文件是否存在
     * 
     * @param fileUrl 文件URL
     * @return 是否存在
     */
    boolean fileExists(String fileUrl);
}
