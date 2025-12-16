package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.software.collegeinternshipmanagementsystem.dto.request.WarningHandleRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.WarningResponse;
import com.software.collegeinternshipmanagementsystem.entity.Checkin;
import com.software.collegeinternshipmanagementsystem.entity.Diary;
import com.software.collegeinternshipmanagementsystem.entity.InternshipApplication;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.entity.Warning;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.CheckinMapper;
import com.software.collegeinternshipmanagementsystem.mapper.DiaryMapper;
import com.software.collegeinternshipmanagementsystem.mapper.InternshipApplicationMapper;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.mapper.WarningMapper;
import com.software.collegeinternshipmanagementsystem.service.WarningService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 异常预警服务实现
 */
@Service
@RequiredArgsConstructor
public class WarningServiceImpl implements WarningService {
    
    private final WarningMapper warningMapper;
    private final UserMapper userMapper;
    private final CheckinMapper checkinMapper;
    private final DiaryMapper diaryMapper;
    private final InternshipApplicationMapper applicationMapper;
    
    @Override
    public List<WarningResponse> getWarningList(Long teacherId, String status) {
        LambdaQueryWrapper<Warning> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Warning::getStatus, status);
        }
        
        wrapper.orderByDesc(Warning::getCreateTime);
        
        List<Warning> warnings = warningMapper.selectList(wrapper);
        
        return warnings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public WarningResponse handleWarning(Long id, WarningHandleRequest request, Long teacherId) {
        Warning warning = warningMapper.selectById(id);
        
        if (warning == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 更新处理信息
        warning.setHandlerId(teacherId);
        warning.setHandleComment(request.getHandleComment());
        warning.setStatus("handled");
        warning.setHandleTime(LocalDateTime.now());
        
        warningMapper.updateById(warning);
        
        return convertToResponse(warning);
    }
    
    @Override
    public void generateWarnings() {
        // 获取所有进行中的实习申报
        LambdaQueryWrapper<InternshipApplication> appWrapper = new LambdaQueryWrapper<>();
        appWrapper.eq(InternshipApplication::getStatus, "approved");
        List<InternshipApplication> applications = applicationMapper.selectList(appWrapper);
        
        LocalDate today = LocalDate.now();
        
        for (InternshipApplication application : applications) {
            Long studentId = application.getStudentId();
            Long applicationId = application.getId();
            
            // 检查打卡异常
            checkCheckinWarnings(studentId, applicationId, today);
            
            // 检查日志逾期
            checkDiaryWarnings(studentId, applicationId, today);
        }
    }
    
    private void checkCheckinWarnings(Long studentId, Long applicationId, LocalDate today) {
        // 检查最近3天的打卡记录
        LocalDateTime threeDaysAgo = today.minusDays(3).atStartOfDay();
        
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Checkin::getStudentId, studentId);
        wrapper.eq(Checkin::getApplicationId, applicationId);
        wrapper.ge(Checkin::getCheckinTime, threeDaysAgo);
        
        List<Checkin> recentCheckins = checkinMapper.selectList(wrapper);
        
        // 获取最近3天有打卡的日期
        List<LocalDate> checkinDates = recentCheckins.stream()
                .map(c -> c.getCheckinTime().toLocalDate())
                .distinct()
                .collect(Collectors.toList());
        
        // 计算连续缺卡天数
        int consecutiveMissingDays = 0;
        for (int i = 0; i < 3; i++) {
            LocalDate checkDate = today.minusDays(i);
            if (!checkinDates.contains(checkDate)) {
                consecutiveMissingDays++;
            } else {
                break;
            }
        }
        
        // 如果连续缺卡2天或以上，生成预警
        if (consecutiveMissingDays >= 2) {
            // 检查是否已存在相同的预警
            LambdaQueryWrapper<Warning> warningWrapper = new LambdaQueryWrapper<>();
            warningWrapper.eq(Warning::getStudentId, studentId);
            warningWrapper.eq(Warning::getApplicationId, applicationId);
            warningWrapper.eq(Warning::getType, "absent");
            warningWrapper.eq(Warning::getStatus, "pending");
            
            Long existingCount = warningMapper.selectCount(warningWrapper);
            
            if (existingCount == 0) {
                Warning warning = new Warning();
                warning.setWarningId("WRN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
                warning.setStudentId(studentId);
                warning.setApplicationId(applicationId);
                warning.setType("absent");
                warning.setDescription("学生连续" + consecutiveMissingDays + "天未打卡");
                warning.setLevel(consecutiveMissingDays >= 3 ? "high" : "medium");
                warning.setStatus("pending");
                warning.setCreateTime(LocalDateTime.now());
                
                warningMapper.insert(warning);
            }
        }
    }
    
    private void checkDiaryWarnings(Long studentId, Long applicationId, LocalDate today) {
        // 检查本周是否提交周报
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Diary::getStudentId, studentId);
        wrapper.eq(Diary::getApplicationId, applicationId);
        wrapper.eq(Diary::getType, "weekly");
        wrapper.ge(Diary::getDate, weekStart);
        
        Long weeklyDiaryCount = diaryMapper.selectCount(wrapper);
        
        // 如果本周未提交周报且已经是周五或之后，生成预警
        if (weeklyDiaryCount == 0 && today.getDayOfWeek().getValue() >= 5) {
            // 检查是否已存在相同的预警
            LambdaQueryWrapper<Warning> warningWrapper = new LambdaQueryWrapper<>();
            warningWrapper.eq(Warning::getStudentId, studentId);
            warningWrapper.eq(Warning::getApplicationId, applicationId);
            warningWrapper.eq(Warning::getType, "overdue");
            warningWrapper.eq(Warning::getStatus, "pending");
            warningWrapper.ge(Warning::getCreateTime, weekStart.atStartOfDay());
            
            Long existingCount = warningMapper.selectCount(warningWrapper);
            
            if (existingCount == 0) {
                Warning warning = new Warning();
                warning.setWarningId("WRN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
                warning.setStudentId(studentId);
                warning.setApplicationId(applicationId);
                warning.setType("overdue");
                warning.setDescription("学生本周未提交周报");
                warning.setLevel("medium");
                warning.setStatus("pending");
                warning.setCreateTime(LocalDateTime.now());
                
                warningMapper.insert(warning);
            }
        }
    }
    
    private WarningResponse convertToResponse(Warning warning) {
        WarningResponse response = new WarningResponse();
        BeanUtils.copyProperties(warning, response);
        
        // 获取学生姓名
        User student = userMapper.selectById(warning.getStudentId());
        if (student != null) {
            response.setStudentName(student.getRealName());
        }
        
        // 获取处理人姓名
        if (warning.getHandlerId() != null) {
            User handler = userMapper.selectById(warning.getHandlerId());
            if (handler != null) {
                response.setHandlerName(handler.getRealName());
            }
        }
        
        return response;
    }
}
