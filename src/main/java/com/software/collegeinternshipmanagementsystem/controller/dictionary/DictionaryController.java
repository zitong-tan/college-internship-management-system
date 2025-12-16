package com.software.collegeinternshipmanagementsystem.controller.dictionary;

import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.dto.response.CollegeResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.IndustryResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorResponse;
import com.software.collegeinternshipmanagementsystem.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据字典控制器
 */
@RestController
@RequestMapping("/api/v1/dictionary")
@RequiredArgsConstructor
public class DictionaryController {
    
    private final DictionaryService dictionaryService;
    
    /**
     * 获取学院列表
     * 
     * @return 学院列表
     */
    @GetMapping("/colleges")
    public Result<List<CollegeResponse>> getColleges() {
        List<CollegeResponse> colleges = dictionaryService.getColleges();
        return Result.success(colleges);
    }
    
    /**
     * 获取专业列表
     * 
     * @param collegeId 学院ID(可选)
     * @return 专业列表
     */
    @GetMapping("/majors")
    public Result<List<MajorResponse>> getMajors(
            @RequestParam(required = false) String collegeId) {
        List<MajorResponse> majors = dictionaryService.getMajors(collegeId);
        return Result.success(majors);
    }
    
    /**
     * 获取行业列表
     * 
     * @return 行业列表
     */
    @GetMapping("/industries")
    public Result<List<IndustryResponse>> getIndustries() {
        List<IndustryResponse> industries = dictionaryService.getIndustries();
        return Result.success(industries);
    }
}
