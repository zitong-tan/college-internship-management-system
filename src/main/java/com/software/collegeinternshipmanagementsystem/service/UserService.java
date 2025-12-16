package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.CreateUserRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.ImportUsersRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdatePasswordRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdateProfileRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.UserQueryRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.ImportUsersResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserProfile(Long userId);
    
    /**
     * 更新用户信息
     *
     * @param userId  用户ID
     * @param request 更新请求
     * @return 更新后的用户信息
     */
    UserInfoResponse updateProfile(Long userId, UpdateProfileRequest request);
    
    /**
     * 修改密码
     *
     * @param userId  用户ID
     * @param request 修改密码请求
     */
    void updatePassword(Long userId, UpdatePasswordRequest request);
    
    /**
     * 获取用户列表
     *
     * @param request 查询请求
     * @return 用户列表
     */
    PageResult<UserInfoResponse> getUserList(UserQueryRequest request);
    
    /**
     * 创建用户
     *
     * @param request 创建用户请求
     * @return 用户信息
     */
    UserInfoResponse createUser(CreateUserRequest request);
    
    /**
     * 批量导入用户
     *
     * @param request 导入请求
     * @return 导入结果
     */
    ImportUsersResponse importUsers(ImportUsersRequest request);
}
