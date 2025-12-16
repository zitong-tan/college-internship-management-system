package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.software.collegeinternshipmanagementsystem.dto.request.DiaryRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.DiaryReviewRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.DiaryResponse;
import com.software.collegeinternshipmanagementsystem.entity.Diary;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.DiaryMapper;
import com.software.collegeinternshipmanagementsystem.service.DiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 实习日志服务实现
 */
@Service
@RequiredArgsConstructor
public class DiaryServiceImpl implements DiaryService {
    
    private final DiaryMapper diaryMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    public DiaryResponse submitDiary(DiaryRequest request, Long studentId) {
        // 创建日志记录
        Diary diary = new Diary();
        diary.setDiaryId("DRY" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        diary.setApplicationId(request.getApplicationId());
        diary.setStudentId(studentId);
        diary.setType(request.getType());
        diary.setDate(request.getDate());
        diary.setTitle(request.getTitle());
        diary.setContent(request.getContent());
        diary.setWorkContent(request.getWorkContent());
        diary.setGains(request.getGains());
        diary.setProblems(request.getProblems());
        diary.setStatus("pending");
        diary.setSubmitTime(LocalDateTime.now());
        
        // 将附件列表转换为JSON字符串
        if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
            try {
                diary.setAttachments(objectMapper.writeValueAsString(request.getAttachments()));
            } catch (JsonProcessingException e) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR);
            }
        }
        
        diaryMapper.insert(diary);
        
        return convertToResponse(diary);
    }
    
    @Override
    public List<DiaryResponse> getDiaryList(Long applicationId, Long studentId, String status) {
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        
        if (applicationId != null) {
            wrapper.eq(Diary::getApplicationId, applicationId);
        }
        
        if (studentId != null) {
            wrapper.eq(Diary::getStudentId, studentId);
        }
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Diary::getStatus, status);
        }
        
        wrapper.orderByDesc(Diary::getSubmitTime);
        
        List<Diary> diaries = diaryMapper.selectList(wrapper);
        
        return diaries.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public DiaryResponse getDiaryDetail(Long id) {
        Diary diary = diaryMapper.selectById(id);
        
        if (diary == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        return convertToResponse(diary);
    }
    
    @Override
    public DiaryResponse reviewDiary(Long id, DiaryReviewRequest request, Long teacherId) {
        Diary diary = diaryMapper.selectById(id);
        
        if (diary == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 更新批阅信息
        diary.setTeacherComment(request.getTeacherComment());
        diary.setScore(request.getScore());
        diary.setStatus("reviewed");
        diary.setReviewTime(LocalDateTime.now());
        
        diaryMapper.updateById(diary);
        
        return convertToResponse(diary);
    }
    
    private DiaryResponse convertToResponse(Diary diary) {
        DiaryResponse response = new DiaryResponse();
        BeanUtils.copyProperties(diary, response);
        
        // 将JSON字符串转换为附件列表
        if (diary.getAttachments() != null && !diary.getAttachments().isEmpty()) {
            try {
                List<String> attachments = objectMapper.readValue(diary.getAttachments(), 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                response.setAttachments(attachments);
            } catch (JsonProcessingException e) {
                response.setAttachments(new ArrayList<>());
            }
        }
        
        return response;
    }
}
