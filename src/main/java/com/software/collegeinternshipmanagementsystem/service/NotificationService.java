package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.NotificationQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.SendNotificationRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.NotificationListResponse;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 获取通知列表
     *
     * @param userId  用户ID
     * @param request 查询请求
     * @return 通知列表
     */
    NotificationListResponse getNotifications(Long userId, NotificationQueryRequest request);
    
    /**
     * 标记通知为已读
     *
     * @param userId         用户ID
     * @param notificationId 通知ID
     */
    void markAsRead(Long userId, Long notificationId);
    
    /**
     * 发送通知
     *
     * @param request 发送通知请求
     */
    void sendNotification(SendNotificationRequest request);
    
    /**
     * 创建状态变更通知
     *
     * @param userId  用户ID
     * @param type    通知类型
     * @param title   标题
     * @param content 内容
     */
    void createStatusChangeNotification(Long userId, String type, String title, String content);
}
