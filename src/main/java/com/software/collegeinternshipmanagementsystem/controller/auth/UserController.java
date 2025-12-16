package com.software.collegeinternshipmanagementsystem.controller.auth;

import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdatePasswordRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdateProfileRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import com.software.collegeinternshipmanagementsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户信息控制器
 */
@Tag(name = "用户信息管理", description = "用户信息查询和修改接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取用户信息
     */
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/profile")
    public Result<UserInfoResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoResponse response = userService.getUserProfile(userId);
        return Result.success(response);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "更新当前登录用户的个人信息")
    @PutMapping("/profile")
    public Result<UserInfoResponse> updateProfile(
            HttpServletRequest request,
            @Valid @RequestBody UpdateProfileRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        UserInfoResponse response = userService.updateProfile(userId, updateRequest);
        return Result.success(response);
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "修改当前登录用户的密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(
            HttpServletRequest request,
            @Valid @RequestBody UpdatePasswordRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, updateRequest);
        return Result.success();
    }
}
