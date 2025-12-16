package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.LoginRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应(包含 token 和用户信息)
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 用户登出
     *
     * @param username 用户名
     */
    void logout(String username);
}
