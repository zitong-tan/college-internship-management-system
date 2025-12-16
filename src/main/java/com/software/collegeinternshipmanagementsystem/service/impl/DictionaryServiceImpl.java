package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;
import com.software.collegeinternshipmanagementsystem.entity.College;
import com.software.collegeinternshipmanagementsystem.entity.Major;
import com.software.collegeinternshipmanagementsystem.mapper.CollegeMapper;
import com.software.collegeinternshipmanagementsystem.mapper.MajorMapper;
import com.software.collegeinternshipmanagementsystem.service.CacheService;
import com.software.collegeinternshipmanagementsystem.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据字典服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryServiceImpl implements DictionaryService {
    
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final CacheService cacheService;
    
    /**
     * 获取学院列表
     */
    @Override
    public List<CollegeResponse> getColleges() {
        // 先从缓存获取
        List<CollegeResponse> cachedColleges = cacheService.getCachedColleges();
        if (cachedColleges != null && !cachedColleges.isEmpty()) {
            log.debug("Retrieved colleges from cache");
            return cachedColleges;
        }
        
        // 缓存未命中,从数据库查询
        List<College> colleges = collegeMapper.selectList(null);
        List<CollegeResponse> result = colleges.stream()
                .map(college -> new CollegeResponse(
                        college.getCollegeId(),
                        college.getCollegeName()
                ))
                .collect(Collectors.toList());
        
        // 缓存结果
        cacheService.cacheColleges(result);
        
        return result;
    }
    
    /**
     * 获取专业列表
     */
    @Override
    public List<MajorResponse> getMajors(String collegeId) {
        // 先从缓存获取
        List<MajorResponse> cachedMajors = cacheService.getCachedMajors(collegeId);
        if (cachedMajors != null && !cachedMajors.isEmpty()) {
            log.debug("Retrieved majors from cache for collegeId: {}", collegeId);
            return cachedMajors;
        }
        
        // 缓存未命中,从数据库查询
        LambdaQueryWrapper<Major> queryWrapper = new LambdaQueryWrapper<>();
        if (collegeId != null && !collegeId.trim().isEmpty()) {
            queryWrapper.eq(Major::getCollegeId, collegeId);
        }
        
        List<Major> majors = majorMapper.selectList(queryWrapper);
        
        // 获取所有学院信息用于关联
        List<College> colleges = collegeMapper.selectList(null);
        Map<String, String> collegeMap = new HashMap<>();
        for (College college : colleges) {
            collegeMap.put(college.getCollegeId(), college.getCollegeName());
        }
        
        // 转换为响应DTO
        List<MajorResponse> result = majors.stream()
                .map(major -> new MajorResponse(
                        major.getMajorId(),
                        major.getMajorName(),
                        major.getCollegeId(),
                        collegeMap.get(major.getCollegeId())
                ))
                .collect(Collectors.toList());
        
        // 缓存结果
        cacheService.cacheMajors(collegeId, result);
        
        return result;
    }
    
    /**
     * 获取行业列表
     * 返回预定义的行业分类
     */
    @Override
    public List<IndustryResponse> getIndustries() {
        // 先从缓存获取
        List<IndustryResponse> cachedIndustries = cacheService.getCachedIndustries();
        if (cachedIndustries != null && !cachedIndustries.isEmpty()) {
            log.debug("Retrieved industries from cache");
            return cachedIndustries;
        }
        
        // 缓存未命中,构建行业列表
        List<IndustryResponse> industries = new ArrayList<>();
        
        // 预定义行业列表
        industries.add(new IndustryResponse("IT", "互联网/IT"));
        industries.add(new IndustryResponse("FINANCE", "金融"));
        industries.add(new IndustryResponse("EDUCATION", "教育"));
        industries.add(new IndustryResponse("MANUFACTURING", "制造业"));
        industries.add(new IndustryResponse("RETAIL", "零售/电商"));
        industries.add(new IndustryResponse("HEALTHCARE", "医疗健康"));
        industries.add(new IndustryResponse("REAL_ESTATE", "房地产/建筑"));
        industries.add(new IndustryResponse("MEDIA", "传媒/广告"));
        industries.add(new IndustryResponse("CONSULTING", "咨询/专业服务"));
        industries.add(new IndustryResponse("LOGISTICS", "物流/运输"));
        industries.add(new IndustryResponse("ENERGY", "能源/化工"));
        industries.add(new IndustryResponse("TELECOM", "通信/电信"));
        industries.add(new IndustryResponse("AUTOMOTIVE", "汽车"));
        industries.add(new IndustryResponse("AGRICULTURE", "农业"));
        industries.add(new IndustryResponse("TOURISM", "旅游/酒店"));
        industries.add(new IndustryResponse("GOVERNMENT", "政府/公共事业"));
        industries.add(new IndustryResponse("OTHER", "其他"));
        
        // 缓存结果
        cacheService.cacheIndustries(industries);
        
        return industries;
    }
}
