package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.UserInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 缓存服务测试类
 */
@SpringBootTest
class CacheServiceTest {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @BeforeEach
    void setUp() {
        // 清空 Redis 测试数据
        redisTemplate.keys("*").forEach(redisTemplate::delete);
    }

    @Test
    void testCacheAndGetToken() {
        // Given
        String username = "testuser";
        String token = "test-jwt-token-12345";

        // When
        cacheService.cacheToken(username, token);
        String cachedToken = cacheService.getCachedToken(username);

        // Then
        assertNotNull(cachedToken);
        assertEquals(token, cachedToken);
    }

    @Test
    void testIsTokenValid() {
        // Given
        String username = "testuser";
        String token = "test-jwt-token-12345";
        cacheService.cacheToken(username, token);

        // When & Then
        assertTrue(cacheService.isTokenValid(username, token));
        assertFalse(cacheService.isTokenValid(username, "wrong-token"));
        assertFalse(cacheService.isTokenValid("wronguser", token));
    }

    @Test
    void testEvictToken() {
        // Given
        String username = "testuser";
        String token = "test-jwt-token-12345";
        cacheService.cacheToken(username, token);

        // When
        cacheService.evictToken(username);
        String cachedToken = cacheService.getCachedToken(username);

        // Then
        assertNull(cachedToken);
    }

    @Test
    void testCacheAndGetUserInfo() {
        // Given
        Long userId = 1L;
        UserInfoResponse userInfo = new UserInfoResponse();
        userInfo.setId(userId);
        userInfo.setUsername("testuser");
        userInfo.setRealName("Test User");
        userInfo.setRole("student");

        // When
        cacheService.cacheUserInfo(userId, userInfo);
        UserInfoResponse cachedUserInfo = cacheService.getCachedUserInfo(userId);

        // Then
        assertNotNull(cachedUserInfo);
        assertEquals(userId, cachedUserInfo.getId());
        assertEquals("testuser", cachedUserInfo.getUsername());
        assertEquals("Test User", cachedUserInfo.getRealName());
    }

    @Test
    void testEvictUserInfo() {
        // Given
        Long userId = 1L;
        UserInfoResponse userInfo = new UserInfoResponse();
        userInfo.setId(userId);
        userInfo.setUsername("testuser");
        cacheService.cacheUserInfo(userId, userInfo);

        // When
        cacheService.evictUserInfo(userId);
        UserInfoResponse cachedUserInfo = cacheService.getCachedUserInfo(userId);

        // Then
        assertNull(cachedUserInfo);
    }

    @Test
    void testCacheAndGetColleges() {
        // Given
        List<CollegeResponse> colleges = Arrays.asList(
                new CollegeResponse("CS", "计算机学院"),
                new CollegeResponse("EE", "电子工程学院")
        );

        // When
        cacheService.cacheColleges(colleges);
        List<CollegeResponse> cachedColleges = cacheService.getCachedColleges();

        // Then
        assertNotNull(cachedColleges);
        assertEquals(2, cachedColleges.size());
        assertEquals("CS", cachedColleges.get(0).getCollegeId());
        assertEquals("计算机学院", cachedColleges.get(0).getCollegeName());
    }

    @Test
    void testCacheAndGetMajors() {
        // Given
        String collegeId = "CS";
        List<MajorResponse> majors = Arrays.asList(
                new MajorResponse("CS01", "软件工程", "CS", "计算机学院"),
                new MajorResponse("CS02", "计算机科学", "CS", "计算机学院")
        );

        // When
        cacheService.cacheMajors(collegeId, majors);
        List<MajorResponse> cachedMajors = cacheService.getCachedMajors(collegeId);

        // Then
        assertNotNull(cachedMajors);
        assertEquals(2, cachedMajors.size());
        assertEquals("CS01", cachedMajors.get(0).getMajorId());
        assertEquals("软件工程", cachedMajors.get(0).getMajorName());
    }

    @Test
    void testCacheAndGetIndustries() {
        // Given
        List<IndustryResponse> industries = Arrays.asList(
                new IndustryResponse("IT", "互联网/IT"),
                new IndustryResponse("FINANCE", "金融")
        );

        // When
        cacheService.cacheIndustries(industries);
        List<IndustryResponse> cachedIndustries = cacheService.getCachedIndustries();

        // Then
        assertNotNull(cachedIndustries);
        assertEquals(2, cachedIndustries.size());
        assertEquals("IT", cachedIndustries.get(0).getCode());
        assertEquals("互联网/IT", cachedIndustries.get(0).getName());
    }

    @Test
    void testEvictAllDictionaries() {
        // Given
        List<CollegeResponse> colleges = Arrays.asList(
                new CollegeResponse("CS", "计算机学院")
        );
        List<MajorResponse> majors = Arrays.asList(
                new MajorResponse("CS01", "软件工程", "CS", "计算机学院")
        );
        List<IndustryResponse> industries = Arrays.asList(
                new IndustryResponse("IT", "互联网/IT")
        );

        cacheService.cacheColleges(colleges);
        cacheService.cacheMajors("CS", majors);
        cacheService.cacheIndustries(industries);

        // When
        cacheService.evictAllDictionaries();

        // Then
        assertNull(cacheService.getCachedColleges());
        assertNull(cacheService.getCachedMajors("CS"));
        assertNull(cacheService.getCachedIndustries());
    }

    @Test
    void testGetNonExistentCache() {
        // When & Then
        assertNull(cacheService.getCachedToken("nonexistent"));
        assertNull(cacheService.getCachedUserInfo(999L));
        assertNull(cacheService.getCachedColleges());
        assertNull(cacheService.getCachedMajors("nonexistent"));
        assertNull(cacheService.getCachedIndustries());
    }
}
