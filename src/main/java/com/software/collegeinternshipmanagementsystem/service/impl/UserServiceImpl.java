package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.CreateUserRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.ImportUsersRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdatePasswordRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdateProfileRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UserQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.ImportUsersResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.service.CacheService;
import com.software.collegeinternshipmanagementsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final CacheService cacheService;

    @Override
    public UserInfoResponse getUserProfile(Long userId) {
        // 先从缓存获取
        UserInfoResponse cachedUser = cacheService.getCachedUserInfo(userId);
        if (cachedUser != null) {
            log.debug("Retrieved user info from cache: userId={}", userId);
            return cachedUser;
        }
        
        // 缓存未命中,从数据库查询
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        
        // 缓存用户信息
        cacheService.cacheUserInfo(userId, response);
        
        return response;
    }

    @Override
    public UserInfoResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 更新用户信息
        if (StringUtils.hasText(request.getRealName())) {
            user.setRealName(request.getRealName());
        }
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
        }
        
        userMapper.updateById(user);
        
        // 清除用户信息缓存
        cacheService.evictUserInfo(userId);
        
        log.info("User profile updated: userId={}", userId);
        
        // 返回更新后的用户信息
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        
        // 更新缓存
        cacheService.cacheUserInfo(userId, response);
        
        return response;
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordRequest request) {
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 验证旧密码（明文比对）
        if (!request.getOldPassword().equals(user.getPassword())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "旧密码不正确");
        }
        
        // 直接存储明文密码
        user.setPassword(request.getNewPassword());
        
        userMapper.updateById(user);
        
        // 清除用户信息缓存
        cacheService.evictUserInfo(userId);
        
        log.info("User password updated: userId={}", userId);
    }

    @Override
    public PageResult<UserInfoResponse> getUserList(UserQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(request.getUsername())) {
            queryWrapper.like(User::getUsername, request.getUsername());
        }
        if (StringUtils.hasText(request.getRealName())) {
            queryWrapper.like(User::getRealName, request.getRealName());
        }
        if (StringUtils.hasText(request.getRole())) {
            queryWrapper.eq(User::getRole, request.getRole());
        }
        if (StringUtils.hasText(request.getCollege())) {
            queryWrapper.eq(User::getCollege, request.getCollege());
        }
        if (StringUtils.hasText(request.getMajor())) {
            queryWrapper.eq(User::getMajor, request.getMajor());
        }
        if (StringUtils.hasText(request.getStatus())) {
            queryWrapper.eq(User::getStatus, request.getStatus());
        }
        
        queryWrapper.orderByDesc(User::getCreateTime);
        
        // 分页查询
        Page<User> page = new Page<>(request.getCurrent(), request.getSize());
        IPage<User> userPage = userMapper.selectPage(page, queryWrapper);
        
        // 转换为响应对象
        List<UserInfoResponse> responseList = userPage.getRecords().stream()
                .map(user -> {
                    UserInfoResponse response = new UserInfoResponse();
                    BeanUtils.copyProperties(user, response);
                    return response;
                })
                .collect(Collectors.toList());
        
        return PageResult.of(responseList, userPage.getTotal(), request.getCurrent(), request.getSize());
    }

    @Override
    public UserInfoResponse createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "用户名已存在");
        }
        
        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(request, user);
        
        // 直接存储明文密码
        user.setPassword(request.getPassword());
        user.setStatus("active");
        
        userMapper.insert(user);
        
        log.info("User created: username={}, role={}", request.getUsername(), request.getRole());
        
        // 返回用户信息
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        
        return response;
    }

    @Override
    public ImportUsersResponse importUsers(ImportUsersRequest request) {
        int successCount = 0;
        int failureCount = 0;
        List<String> failureReasons = new ArrayList<>();
        
        for (CreateUserRequest userRequest : request.getUsers()) {
            try {
                // 检查用户名是否已存在
                LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(User::getUsername, userRequest.getUsername());
                Long count = userMapper.selectCount(queryWrapper);
                
                if (count > 0) {
                    failureCount++;
                    failureReasons.add("用户名 " + userRequest.getUsername() + " 已存在");
                    continue;
                }
                
                // 创建用户
                User user = new User();
                BeanUtils.copyProperties(userRequest, user);
                
                // 直接存储明文密码
                user.setPassword(userRequest.getPassword());
                user.setStatus("active");
                
                userMapper.insert(user);
                successCount++;
                
            } catch (Exception e) {
                failureCount++;
                failureReasons.add("用户 " + userRequest.getUsername() + " 导入失败: " + e.getMessage());
                log.error("Failed to import user: {}", userRequest.getUsername(), e);
            }
        }
        
        log.info("Users imported: success={}, failure={}", successCount, failureCount);
        
        return ImportUsersResponse.builder()
                .successCount(successCount)
                .failureCount(failureCount)
                .failureReasons(failureReasons)
                .build();
    }
}
