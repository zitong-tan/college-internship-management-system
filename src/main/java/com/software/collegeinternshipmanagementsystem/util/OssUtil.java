package com.software.collegeinternshipmanagementsystem.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * OSS工具类
 * 提供文件路径生成、文件格式验证等工具方法
 */
public class OssUtil {
    
    /**
     * 支持的图片格式
     */
    private static final List<String> IMAGE_FORMATS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    /**
     * 支持的文档格式
     */
    private static final List<String> DOCUMENT_FORMATS = Arrays.asList(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );
    
    /**
     * 支持的视频格式
     */
    private static final List<String> VIDEO_FORMATS = Arrays.asList(
            "mp4", "avi", "mov", "wmv", "flv", "mkv"
    );
    
    /**
     * 最大文件大小 (50MB)
     */
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;
    
    /**
     * 生成文件存储路径
     * 格式: 类型/年月日/UUID.扩展名
     * 
     * @param originalFilename 原始文件名
     * @param fileType 文件类型 (application/diary/achievement等)
     * @return 生成的文件路径
     */
    public static String generateFilePath(String originalFilename, String fileType) {
        // 获取文件扩展名
        String extension = getFileExtension(originalFilename);
        
        // 生成日期路径
        String datePath = DateUtil.format(new Date(), "yyyyMMdd");
        
        // 生成唯一文件名
        String uniqueFileName = IdUtil.simpleUUID() + "." + extension;
        
        // 组合完整路径
        return String.format("%s/%s/%s", fileType, datePath, uniqueFileName);
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param filename 文件名
     * @return 扩展名(小写)
     */
    public static String getFileExtension(String filename) {
        if (StrUtil.isBlank(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * 验证文件格式是否支持
     * 
     * @param filename 文件名
     * @return 是否支持
     */
    public static boolean isSupportedFormat(String filename) {
        String extension = getFileExtension(filename);
        return IMAGE_FORMATS.contains(extension) 
                || DOCUMENT_FORMATS.contains(extension)
                || VIDEO_FORMATS.contains(extension);
    }
    
    /**
     * 验证文件大小是否超限
     * 
     * @param fileSize 文件大小(字节)
     * @return 是否超限
     */
    public static boolean isFileSizeExceeded(long fileSize) {
        return fileSize > MAX_FILE_SIZE;
    }
    
    /**
     * 判断是否为图片文件
     * 
     * @param filename 文件名
     * @return 是否为图片
     */
    public static boolean isImage(String filename) {
        String extension = getFileExtension(filename);
        return IMAGE_FORMATS.contains(extension);
    }
    
    /**
     * 判断是否为文档文件
     * 
     * @param filename 文件名
     * @return 是否为文档
     */
    public static boolean isDocument(String filename) {
        String extension = getFileExtension(filename);
        return DOCUMENT_FORMATS.contains(extension);
    }
    
    /**
     * 判断是否为视频文件
     * 
     * @param filename 文件名
     * @return 是否为视频
     */
    public static boolean isVideo(String filename) {
        String extension = getFileExtension(filename);
        return VIDEO_FORMATS.contains(extension);
    }
    
    /**
     * 格式化文件大小
     * 
     * @param size 文件大小(字节)
     * @return 格式化后的大小字符串
     */
    public static String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
