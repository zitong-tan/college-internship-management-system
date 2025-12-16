package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.software.collegeinternshipmanagementsystem.dto.request.LoginRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.LoginResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.service.AuthService;
import com.software.collegeinternshipmanagementsystem.service.CacheService;
import com.software.collegeinternshipmanagementsystem.util.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final CacheService cacheService;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername())
                    .eq(User::getRole, request.getRole());
        
        User user = userMapper.selectOne(queryWrapper);
        
        // 验证用户是否存在
        if (user == null) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        
        // 验证密码（明文比对）
        if (!request.getPassword().equals(user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        
        // 检查用户状态
        if (!"active".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "用户账号已被禁用");
        }
        
        // 生成 token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());
        
        // 将 token 存入 Redis 缓存
        cacheService.cacheToken(user.getUsername(), token);
        
        // 构建用户信息响应
        UserInfoResponse userInfo = new UserInfoResponse();
        BeanUtils.copyProperties(user, userInfo);
        
        // 缓存用户信息
        cacheService.cacheUserInfo(user.getId(), userInfo);
        
        // 构建登录响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setUserInfo(userInfo);
        
        log.info("User logged in successfully: username={}, role={}", user.getUsername(), user.getRole());
        
        return response;
    }

    @Override
    public void logout(String username) {
        // 从 Redis 中删除 token 缓存
        cacheService.evictToken(username);
        
        log.info("User logged out successfully: username={}", username);
    }
}
