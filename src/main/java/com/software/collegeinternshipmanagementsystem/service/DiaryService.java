package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.DiaryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.DiaryReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.DiaryResponse;

import java.util.List;

/**
 * 实习日志服务接口
 */
public interface DiaryService {
    
    /**
     * 提交日志
     */
    DiaryResponse submitDiary(DiaryRequest request, Long studentId);
    
    /**
     * 获取日志列表
     */
    List<DiaryResponse> getDiaryList(Long applicationId, Long studentId, String status);
    
    /**
     * 获取日志详情
     */
    DiaryResponse getDiaryDetail(Long id);
    
    /**
     * 批阅日志
     */
    DiaryResponse reviewDiary(Long id, DiaryReviewRequest request, Long teacherId);
}
