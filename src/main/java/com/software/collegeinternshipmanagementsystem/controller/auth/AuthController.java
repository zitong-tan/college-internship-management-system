package com.software.collegeinternshipmanagementsystem.controller.auth;

import com.software.collegeinternshipmanagementsystem.annotation.OperationLog;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.request.LoginRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.LoginResponse;
import com.software.collegeinternshipmanagementsystem.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户登录、登出接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户使用用户名、密码和角色登录系统")
    @OperationLog(value = "用户登录", type = "AUTH")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    /**
     * 用户登出
     */
    @Operation(summary = "用户登出", description = "用户登出系统,使当前 token 失效")
    @OperationLog(value = "用户登出", type = "AUTH")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        authService.logout(username);
        return Result.success();
    }
}
