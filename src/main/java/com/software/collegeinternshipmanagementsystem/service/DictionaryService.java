package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;

import java.util.List;

/**
 * 数据字典服务接口
 */
public interface DictionaryService {
    
    /**
     * 获取学院列表
     * 
     * @return 学院列表
     */
    List<CollegeResponse> getColleges();
    
    /**
     * 获取专业列表
     * 
     * @param collegeId 学院ID(可选)
     * @return 专业列表
     */
    List<MajorResponse> getMajors(String collegeId);
    
    /**
     * 获取行业列表
     * 
     * @return 行业列表
     */
    List<IndustryResponse> getIndustries();
}
