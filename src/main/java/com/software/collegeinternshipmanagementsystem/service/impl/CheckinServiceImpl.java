package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.software.collegeinternshipmanagementsystem.dto.request.CheckinRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinListResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinResponse;
import com.software.collegeinternshipmanagementsystem.entity.Checkin;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.CheckinMapper;
import com.software.collegeinternshipmanagementsystem.service.CheckinService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 打卡服务实现
 */
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {
    
    private final CheckinMapper checkinMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    public CheckinResponse submitCheckin(CheckinRequest request, Long studentId) {
        // 创建打卡记录
        Checkin checkin = new Checkin();
        checkin.setCheckinId("CHK" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        checkin.setApplicationId(request.getApplicationId());
        checkin.setStudentId(studentId);
        checkin.setCheckinTime(request.getCheckinTime());
        checkin.setLatitude(request.getLatitude());
        checkin.setLongitude(request.getLongitude());
        checkin.setAddress(request.getAddress());
        checkin.setRemark(request.getRemark());
        checkin.setStatus("normal");
        checkin.setCreateTime(LocalDateTime.now());
        
        // 将照片列表转换为JSON字符串
        if (request.getPhotos() != null && !request.getPhotos().isEmpty()) {
            try {
                checkin.setPhotos(objectMapper.writeValueAsString(request.getPhotos()));
            } catch (JsonProcessingException e) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR);
            }
        }
        
        checkinMapper.insert(checkin);
        
        return convertToResponse(checkin);
    }
    
    @Override
    public CheckinListResponse getCheckinList(Long applicationId, Long studentId) {
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Checkin::getApplicationId, applicationId);
        wrapper.eq(Checkin::getStudentId, studentId);
        wrapper.orderByDesc(Checkin::getCheckinTime);
        
        List<Checkin> checkins = checkinMapper.selectList(wrapper);
        
        // 转换为响应DTO
        List<CheckinResponse> responses = checkins.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        // 计算统计信息
        CheckinListResponse.CheckinStatistics statistics = calculateStatistics(checkins);
        
        CheckinListResponse response = new CheckinListResponse();
        response.setCheckins(responses);
        response.setStatistics(statistics);
        
        return response;
    }
    
    private CheckinResponse convertToResponse(Checkin checkin) {
        CheckinResponse response = new CheckinResponse();
        BeanUtils.copyProperties(checkin, response);
        
        // 将JSON字符串转换为照片列表
        if (checkin.getPhotos() != null && !checkin.getPhotos().isEmpty()) {
            try {
                List<String> photos = objectMapper.readValue(checkin.getPhotos(), 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                response.setPhotos(photos);
            } catch (JsonProcessingException e) {
                response.setPhotos(new ArrayList<>());
            }
        }
        
        return response;
    }
    
    private CheckinListResponse.CheckinStatistics calculateStatistics(List<Checkin> checkins) {
        CheckinListResponse.CheckinStatistics statistics = new CheckinListResponse.CheckinStatistics();
        
        statistics.setTotalCount(checkins.size());
        
        long normalCount = checkins.stream()
                .filter(c -> "normal".equals(c.getStatus()))
                .count();
        statistics.setNormalCount((int) normalCount);
        statistics.setAbnormalCount(checkins.size() - (int) normalCount);
        
        // 计算连续打卡天数
        statistics.setConsecutiveDays(calculateConsecutiveDays(checkins));
        
        return statistics;
    }
    
    private Integer calculateConsecutiveDays(List<Checkin> checkins) {
        if (checkins.isEmpty()) {
            return 0;
        }
        
        // 按日期分组，获取打卡日期列表
        List<LocalDate> checkinDates = checkins.stream()
                .map(c -> c.getCheckinTime().toLocalDate())
                .distinct()
                .sorted((d1, d2) -> d2.compareTo(d1)) // 降序排列
                .collect(Collectors.toList());
        
        if (checkinDates.isEmpty()) {
            return 0;
        }
        
        // 从最近的日期开始计算连续天数
        int consecutiveDays = 1;
        LocalDate currentDate = checkinDates.get(0);
        
        for (int i = 1; i < checkinDates.size(); i++) {
            LocalDate previousDate = checkinDates.get(i);
            if (currentDate.minusDays(1).equals(previousDate)) {
                consecutiveDays++;
                currentDate = previousDate;
            } else {
                break;
            }
        }
        
        return consecutiveDays;
    }
}
