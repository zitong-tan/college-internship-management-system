package com.software.collegeinternshipmanagementsystem.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 * 定义系统中所有的错误码和错误消息
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {
    
    // 通用错误码
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    
    // 认证相关错误码 (1xxx)
    INVALID_CREDENTIALS(1001, "用户名或密码错误"),
    TOKEN_EXPIRED(1002, "Token已失效"),
    NO_PERMISSION(1003, "无访问权限"),
    USER_NOT_FOUND(1004, "用户不存在"),
    USER_DISABLED(1005, "用户已被禁用"),
    PASSWORD_ERROR(1006, "密码错误"),
    
    // 申报相关错误码 (2xxx)
    APPLICATION_INCOMPLETE(2001, "申报信息不完整"),
    APPLICATION_EXISTS(2002, "申报已存在"),
    STATUS_NOT_MODIFIABLE(2003, "状态不允许修改"),
    APPLICATION_NOT_FOUND(2004, "申报不存在"),
    APPLICATION_CANCELLED(2005, "申报已撤销"),
    
    // 文件相关错误码 (3xxx)
    FILE_UPLOAD_FAILED(3001, "文件上传失败"),
    FILE_FORMAT_UNSUPPORTED(3002, "文件格式不支持"),
    FILE_SIZE_EXCEEDED(3003, "文件大小超限"),
    FILE_NOT_FOUND(3004, "文件不存在"),
    
    // 数据相关错误码 (4xxx)
    DATA_NOT_FOUND(4001, "数据不存在"),
    DATA_DELETED(4002, "数据已被删除"),
    DATA_DUPLICATE(4003, "数据重复"),
    DATA_INVALID(4004, "数据无效"),
    
    // 系统相关错误码 (5xxx)
    SYSTEM_BUSY(5001, "系统繁忙，请稍后重试"),
    DATABASE_ERROR(5002, "数据库操作失败"),
    CACHE_ERROR(5003, "缓存操作失败"),
    EXTERNAL_SERVICE_ERROR(5004, "外部服务调用失败");
    
    /**
     * 错误码
     */
    private final Integer code;
    
    /**
     * 错误消息
     */
    private final String message;
}
