package com.software.collegeinternshipmanagementsystem.controller.system;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.CreateUserRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.ImportUsersRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.NotificationQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.SendNotificationRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.SetTeacherPermissionRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdateSystemConfigRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UserQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.ImportUsersResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.NotificationListResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.SystemConfigResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.TeacherPermissionResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import com.software.collegeinternshipmanagementsystem.service.NotificationService;
import com.software.collegeinternshipmanagementsystem.service.SystemConfigService;
import com.software.collegeinternshipmanagementsystem.service.TeacherPermissionService;
import com.software.collegeinternshipmanagementsystem.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 系统管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/system")
@RequiredArgsConstructor
public class SystemController {

    private final UserService userService;
    private final TeacherPermissionService teacherPermissionService;
    private final NotificationService notificationService;
    private final SystemConfigService systemConfigService;

    /**
     * 获取用户列表
     */
    @GetMapping("/users")
    public Result<PageResult<UserInfoResponse>> getUserList(@Valid UserQueryRequest request) {
        PageResult<UserInfoResponse> result = userService.getUserList(request);
        return Result.success(result);
    }

    /**
     * 创建用户
     */
    @PostMapping("/users")
    public Result<UserInfoResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserInfoResponse response = userService.createUser(request);
        return Result.success(response);
    }

    /**
     * 批量导入用户
     */
    @PostMapping("/users/import")
    public Result<ImportUsersResponse> importUsers(@Valid @RequestBody ImportUsersRequest request) {
        ImportUsersResponse response = userService.importUsers(request);
        return Result.success(response);
    }

    /**
     * 获取教师权限
     */
    @GetMapping("/permissions/teacher/{id}")
    public Result<TeacherPermissionResponse> getTeacherPermission(@PathVariable Long id) {
        TeacherPermissionResponse response = teacherPermissionService.getTeacherPermission(id);
        return Result.success(response);
    }

    /**
     * 设置教师权限
     */
    @PutMapping("/permissions/teacher/{id}")
    public Result<TeacherPermissionResponse> setTeacherPermission(
            @PathVariable Long id,
            @Valid @RequestBody SetTeacherPermissionRequest request) {
        request.setTeacherId(id);
        TeacherPermissionResponse response = teacherPermissionService.setTeacherPermission(request);
        return Result.success(response);
    }

    /**
     * 获取通知列表
     */
    @GetMapping("/notifications")
    public Result<NotificationListResponse> getNotifications(
            HttpServletRequest httpRequest,
            @Valid NotificationQueryRequest request) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        NotificationListResponse response = notificationService.getNotifications(userId, request);
        return Result.success(response);
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/notifications/{id}/read")
    public Result<Void> markNotificationAsRead(
            HttpServletRequest httpRequest,
            @PathVariable Long id) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        notificationService.markAsRead(userId, id);
        return Result.success(null);
    }

    /**
     * 发送通知
     */
    @PostMapping("/notifications/send")
    public Result<Void> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        notificationService.sendNotification(request);
        return Result.success(null);
    }

    /**
     * 获取系统配置
     */
    @GetMapping("/config")
    public Result<SystemConfigResponse> getSystemConfig() {
        SystemConfigResponse response = systemConfigService.getSystemConfig();
        return Result.success(response);
    }

    /**
     * 更新系统配置
     */
    @PutMapping("/config")
    public Result<SystemConfigResponse> updateSystemConfig(@Valid @RequestBody UpdateSystemConfigRequest request) {
        SystemConfigResponse response = systemConfigService.updateSystemConfig(request);
        return Result.success(response);
    }
}
