package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.software.collegeinternshipmanagementsystem.dto.request.NotificationQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.SendNotificationRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.NotificationListResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.NotificationResponse;
import com.software.collegeinternshipmanagementsystem.entity.Notification;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.NotificationMapper;
import com.software.collegeinternshipmanagementsystem.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 通知服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public NotificationListResponse getNotifications(Long userId, NotificationQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        
        if (StringUtils.hasText(request.getType())) {
            queryWrapper.eq(Notification::getType, request.getType());
        }
        if (StringUtils.hasText(request.getStatus())) {
            queryWrapper.eq(Notification::getStatus, request.getStatus());
        }
        
        queryWrapper.orderByDesc(Notification::getCreateTime);
        
        // 查询通知列表
        List<Notification> notifications = notificationMapper.selectList(queryWrapper);
        
        // 统计未读数量
        LambdaQueryWrapper<Notification> unreadWrapper = new LambdaQueryWrapper<>();
        unreadWrapper.eq(Notification::getUserId, userId);
        unreadWrapper.eq(Notification::getStatus, "unread");
        Long unreadCount = notificationMapper.selectCount(unreadWrapper);
        
        // 转换为响应对象
        List<NotificationResponse> responseList = notifications.stream()
                .map(notification -> {
                    NotificationResponse response = new NotificationResponse();
                    BeanUtils.copyProperties(notification, response);
                    return response;
                })
                .collect(Collectors.toList());
        
        return NotificationListResponse.builder()
                .notifications(responseList)
                .unreadCount(unreadCount)
                .total((long) notifications.size())
                .build();
    }

    @Override
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        
        if (notification == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 验证通知属于该用户
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 更新状态为已读
        notification.setStatus("read");
        notificationMapper.updateById(notification);
        
        log.info("Notification marked as read: notificationId={}, userId={}", notificationId, userId);
    }

    @Override
    public void sendNotification(SendNotificationRequest request) {
        for (Long userId : request.getUserIds()) {
            createNotification(userId, request.getType(), request.getTitle(), request.getContent());
        }
        
        log.info("Notifications sent: count={}, type={}", request.getUserIds().size(), request.getType());
    }

    @Override
    public void createStatusChangeNotification(Long userId, String type, String title, String content) {
        createNotification(userId, type, title, content);
        log.info("Status change notification created: userId={}, type={}", userId, type);
    }

    private void createNotification(Long userId, String type, String title, String content) {
        Notification notification = new Notification();
        notification.setNotificationId(UUID.randomUUID().toString());
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setStatus("unread");
        
        notificationMapper.insert(notification);
    }
}
