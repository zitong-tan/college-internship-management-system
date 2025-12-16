package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;

import java.util.List;

/**
 * 缓存服务接口
 */
public interface CacheService {
    
    /**
     * 缓存用户信息
     *
     * @param userId 用户ID
     * @param userInfo 用户信息
     */
    void cacheUserInfo(Long userId, UserInfoResponse userInfo);
    
    /**
     * 获取缓存的用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getCachedUserInfo(Long userId);
    
    /**
     * 删除用户信息缓存
     *
     * @param userId 用户ID
     */
    void evictUserInfo(Long userId);
    
    /**
     * 缓存 JWT token
     *
     * @param username 用户名
     * @param token JWT token
     */
    void cacheToken(String username, String token);
    
    /**
     * 获取缓存的 JWT token
     *
     * @param username 用户名
     * @return JWT token
     */
    String getCachedToken(String username);
    
    /**
     * 删除 JWT token 缓存(用于登出)
     *
     * @param username 用户名
     */
    void evictToken(String username);
    
    /**
     * 验证 token 是否在缓存中(用于主动失效)
     *
     * @param username 用户名
     * @param token JWT token
     * @return 是否有效
     */
    boolean isTokenValid(String username, String token);
    
    /**
     * 缓存学院列表
     *
     * @param colleges 学院列表
     */
    void cacheColleges(List<CollegeResponse> colleges);
    
    /**
     * 获取缓存的学院列表
     *
     * @return 学院列表
     */
    List<CollegeResponse> getCachedColleges();
    
    /**
     * 缓存专业列表
     *
     * @param collegeId 学院ID(可选)
     * @param majors 专业列表
     */
    void cacheMajors(String collegeId, List<MajorResponse> majors);
    
    /**
     * 获取缓存的专业列表
     *
     * @param collegeId 学院ID(可选)
     * @return 专业列表
     */
    List<MajorResponse> getCachedMajors(String collegeId);
    
    /**
     * 缓存行业列表
     *
     * @param industries 行业列表
     */
    void cacheIndustries(List<IndustryResponse> industries);
    
    /**
     * 获取缓存的行业列表
     *
     * @return 行业列表
     */
    List<IndustryResponse> getCachedIndustries();
    
    /**
     * 清除所有字典数据缓存
     */
    void evictAllDictionaries();
}
