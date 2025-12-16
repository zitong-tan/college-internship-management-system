package com.software.collegeinternshipmanagementsystem.service.impl;

import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import com.software.collegeinternshipmanagementsystem.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    // 缓存键前缀
    private static final String USER_INFO_PREFIX = "user:info:";
    private static final String TOKEN_PREFIX = "jwt:token:";
    private static final String COLLEGE_LIST_KEY = "dict:colleges";
    private static final String MAJOR_LIST_PREFIX = "dict:majors:";
    private static final String INDUSTRY_LIST_KEY = "dict:industries";

    // 缓存过期时间
    private static final long USER_INFO_EXPIRATION = 30; // 30分钟
    private static final long TOKEN_EXPIRATION = 24; // 24小时
    private static final long DICTIONARY_EXPIRATION = 24; // 24小时

    @Override
    public void cacheUserInfo(Long userId, UserInfoResponse userInfo) {
        String key = USER_INFO_PREFIX + userId;
        redisTemplate.opsForValue().set(key, userInfo, USER_INFO_EXPIRATION, TimeUnit.MINUTES);
        log.debug("Cached user info for userId: {}", userId);
    }

    @Override
    public UserInfoResponse getCachedUserInfo(Long userId) {
        String key = USER_INFO_PREFIX + userId;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof UserInfoResponse) {
            log.debug("Retrieved cached user info for userId: {}", userId);
            return (UserInfoResponse) cached;
        }
        return null;
    }

    @Override
    public void evictUserInfo(Long userId) {
        String key = USER_INFO_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("Evicted user info cache for userId: {}", userId);
    }

    @Override
    public void cacheToken(String username, String token) {
        String key = TOKEN_PREFIX + username;
        redisTemplate.opsForValue().set(key, token, TOKEN_EXPIRATION, TimeUnit.HOURS);
        log.debug("Cached JWT token for username: {}", username);
    }

    @Override
    public String getCachedToken(String username) {
        String key = TOKEN_PREFIX + username;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof String) {
            log.debug("Retrieved cached JWT token for username: {}", username);
            return (String) cached;
        }
        return null;
    }

    @Override
    public void evictToken(String username) {
        String key = TOKEN_PREFIX + username;
        redisTemplate.delete(key);
        log.debug("Evicted JWT token cache for username: {}", username);
    }

    @Override
    public boolean isTokenValid(String username, String token) {
        String cachedToken = getCachedToken(username);
        if (cachedToken == null) {
            log.debug("No cached token found for username: {}", username);
            return false;
        }
        boolean isValid = cachedToken.equals(token);
        log.debug("Token validation for username {}: {}", username, isValid);
        return isValid;
    }

    @Override
    public void cacheColleges(List<CollegeResponse> colleges) {
        redisTemplate.opsForValue().set(COLLEGE_LIST_KEY, colleges, DICTIONARY_EXPIRATION, TimeUnit.HOURS);
        log.debug("Cached {} colleges", colleges.size());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CollegeResponse> getCachedColleges() {
        Object cached = redisTemplate.opsForValue().get(COLLEGE_LIST_KEY);
        if (cached instanceof List) {
            log.debug("Retrieved cached colleges");
            return (List<CollegeResponse>) cached;
        }
        return null;
    }

    @Override
    public void cacheMajors(String collegeId, List<MajorResponse> majors) {
        String key = MAJOR_LIST_PREFIX + (collegeId != null ? collegeId : "all");
        redisTemplate.opsForValue().set(key, majors, DICTIONARY_EXPIRATION, TimeUnit.HOURS);
        log.debug("Cached {} majors for collegeId: {}", majors.size(), collegeId);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<MajorResponse> getCachedMajors(String collegeId) {
        String key = MAJOR_LIST_PREFIX + (collegeId != null ? collegeId : "all");
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof List) {
            log.debug("Retrieved cached majors for collegeId: {}", collegeId);
            return (List<MajorResponse>) cached;
        }
        return null;
    }

    @Override
    public void cacheIndustries(List<IndustryResponse> industries) {
        redisTemplate.opsForValue().set(INDUSTRY_LIST_KEY, industries, DICTIONARY_EXPIRATION, TimeUnit.HOURS);
        log.debug("Cached {} industries", industries.size());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<IndustryResponse> getCachedIndustries() {
        Object cached = redisTemplate.opsForValue().get(INDUSTRY_LIST_KEY);
        if (cached instanceof List) {
            log.debug("Retrieved cached industries");
            return (List<IndustryResponse>) cached;
        }
        return null;
    }

    @Override
    public void evictAllDictionaries() {
        redisTemplate.delete(COLLEGE_LIST_KEY);
        redisTemplate.delete(INDUSTRY_LIST_KEY);
        // Delete all major caches (with pattern)
        redisTemplate.keys(MAJOR_LIST_PREFIX + "*").forEach(redisTemplate::delete);
        log.info("Evicted all dictionary caches");
    }
}
