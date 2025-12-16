package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementEvaluateRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementExcellenceRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.AchievementSubmitRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.AchievementResponse;
import com.software.collegeinternshipmanagementsystem.entity.Achievement;
import com.software.collegeinternshipmanagementsystem.entity.AchievementDocument;
import com.software.collegeinternshipmanagementsystem.entity.InternshipApplication;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.AchievementDocumentMapper;
import com.software.collegeinternshipmanagementsystem.mapper.AchievementMapper;
import com.software.collegeinternshipmanagementsystem.mapper.InternshipApplicationMapper;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 实习成果服务实现
 */
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {
    
    private final AchievementMapper achievementMapper;
    private final AchievementDocumentMapper documentMapper;
    private final UserMapper userMapper;
    private final InternshipApplicationMapper applicationMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AchievementResponse submitAchievement(AchievementSubmitRequest request, Long studentId) {
        // 验证学生是否存在
        User student = userMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 验证申报是否存在
        InternshipApplication application = applicationMapper.selectById(request.getApplicationId());
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证申报是否属于该学生
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 创建成果记录
        Achievement achievement = new Achievement();
        achievement.setAchievementId(generateAchievementId());
        achievement.setApplicationId(request.getApplicationId());
        achievement.setStudentId(studentId);
        achievement.setTitle(request.getTitle());
        achievement.setSummary(request.getSummary());
        achievement.setSelfAttendance(request.getSelfAttendance());
        achievement.setSelfAbility(request.getSelfAbility());
        achievement.setSelfAttitude(request.getSelfAttitude());
        achievement.setSelfOverall(request.getSelfOverall());
        achievement.setSelfComment(request.getSelfComment());
        achievement.setStatus("submitted");
        achievement.setIsExcellent(0);
        achievement.setSubmitTime(LocalDateTime.now());
        
        achievementMapper.insert(achievement);
        
        // 保存文档关联
        if (request.getDocuments() != null && !request.getDocuments().isEmpty()) {
            saveDocuments(achievement.getId(), request.getDocuments());
        }
        
        return getAchievementById(achievement.getId());
    }
    
    @Override
    public AchievementResponse getAchievementById(Long id) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        return convertToResponse(achievement);
    }
    
    @Override
    public PageResult<AchievementResponse> getAchievementList(PageRequest pageRequest, Long studentId, String status) {
        Page<Achievement> page = new Page<>(pageRequest.getCurrent(), pageRequest.getSize());
        
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq(Achievement::getStudentId, studentId);
        }
        
        if (StringUtils.hasText(status)) {
            wrapper.eq(Achievement::getStatus, status);
        }
        
        wrapper.orderByDesc(Achievement::getSubmitTime);
        
        IPage<Achievement> result = achievementMapper.selectPage(page, wrapper);
        
        List<AchievementResponse> responseList = result.getRecords().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return PageResult.of(
                responseList,
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AchievementResponse evaluateAchievement(Long id, AchievementEvaluateRequest request, Long teacherId) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 验证教师是否存在
        User teacher = userMapper.selectById(teacherId);
        if (teacher == null || !"teacher".equals(teacher.getRole())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 计算最终成绩和等级
        int processScore = request.getProcessScore();
        int achievementScore = request.getAchievementScore();
        int finalScore = (int) (processScore * 0.4 + achievementScore * 0.6);
        String level = calculateLevel(finalScore);
        
        // 更新成果评价
        achievement.setProcessScore(processScore);
        achievement.setAchievementScore(achievementScore);
        achievement.setFinalScore(finalScore);
        achievement.setLevel(level);
        achievement.setTeacherComment(request.getTeacherComment());
        achievement.setStatus("evaluated");
        achievement.setEvaluateTime(LocalDateTime.now());
        
        achievementMapper.updateById(achievement);
        
        return getAchievementById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AchievementResponse addToExcellence(Long id, AchievementExcellenceRequest request, Long adminId) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        
        // 验证管理员是否存在
        User admin = userMapper.selectById(adminId);
        if (admin == null || !"admin".equals(admin.getRole())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 验证成果是否已评价
        if (!"evaluated".equals(achievement.getStatus())) {
            throw new BusinessException(ErrorCode.DATA_INVALID.getCode(), "成果尚未评价，无法加入优秀成果库");
        }
        
        // 加入优秀成果库
        achievement.setIsExcellent(1);
        achievement.setExcellenceReason(request.getExcellenceReason());
        
        achievementMapper.updateById(achievement);
        
        return getAchievementById(id);
    }
    
    @Override
    public PageResult<AchievementResponse> getExcellenceList(PageRequest pageRequest, String college, String major, String year) {
        Page<Achievement> page = new Page<>(pageRequest.getCurrent(), pageRequest.getSize());
        
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getIsExcellent, 1);
        
        // 需要关联查询学生信息来过滤学院和专业
        // 这里简化处理，实际应该使用连表查询
        
        wrapper.orderByDesc(Achievement::getEvaluateTime);
        
        IPage<Achievement> result = achievementMapper.selectPage(page, wrapper);
        
        List<AchievementResponse> responseList = result.getRecords().stream()
                .map(this::convertToResponse)
                .filter(response -> {
                    boolean match = true;
                    if (StringUtils.hasText(college)) {
                        match = match && college.equals(response.getCollege());
                    }
                    if (StringUtils.hasText(major)) {
                        match = match && major.equals(response.getMajor());
                    }
                    if (StringUtils.hasText(year)) {
                        match = match && response.getSubmitTime() != null && 
                                String.valueOf(response.getSubmitTime().getYear()).equals(year);
                    }
                    return match;
                })
                .collect(Collectors.toList());
        
        return PageResult.of(
                responseList,
                (long) responseList.size(),
                pageRequest.getCurrent(),
                pageRequest.getSize()
        );
    }
    
    /**
     * 生成成果ID
     */
    private String generateAchievementId() {
        return "ACH" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 保存文档关联
     */
    private void saveDocuments(Long achievementId, List<AchievementSubmitRequest.DocumentInfo> documents) {
        for (AchievementSubmitRequest.DocumentInfo doc : documents) {
            AchievementDocument document = new AchievementDocument();
            document.setAchievementId(achievementId);
            document.setType(doc.getType());
            document.setTypeName(doc.getTypeName());
            document.setName(doc.getName());
            document.setUrl(doc.getUrl());
            document.setSize(doc.getSize());
            document.setUploadTime(LocalDateTime.now());
            documentMapper.insert(document);
        }
    }
    
    /**
     * 计算等级
     */
    private String calculateLevel(int finalScore) {
        if (finalScore >= 90) {
            return "优秀";
        } else if (finalScore >= 80) {
            return "良好";
        } else if (finalScore >= 70) {
            return "中等";
        } else if (finalScore >= 60) {
            return "及格";
        } else {
            return "不及格";
        }
    }
    
    /**
     * 转换为响应对象
     */
    private AchievementResponse convertToResponse(Achievement achievement) {
        AchievementResponse response = new AchievementResponse();
        response.setId(achievement.getId());
        response.setAchievementId(achievement.getAchievementId());
        response.setApplicationId(achievement.getApplicationId());
        response.setStudentId(achievement.getStudentId());
        
        // 获取学生信息
        User student = userMapper.selectById(achievement.getStudentId());
        if (student != null) {
            response.setStudentName(student.getRealName());
            response.setStudentNo(student.getStudentId());
            response.setCollege(student.getCollege());
            response.setMajor(student.getMajor());
        }
        
        response.setTitle(achievement.getTitle());
        response.setSummary(achievement.getSummary());
        response.setSelfAttendance(achievement.getSelfAttendance());
        response.setSelfAbility(achievement.getSelfAbility());
        response.setSelfAttitude(achievement.getSelfAttitude());
        response.setSelfOverall(achievement.getSelfOverall());
        response.setSelfComment(achievement.getSelfComment());
        response.setProcessScore(achievement.getProcessScore());
        response.setAchievementScore(achievement.getAchievementScore());
        response.setFinalScore(achievement.getFinalScore());
        response.setLevel(achievement.getLevel());
        response.setTeacherComment(achievement.getTeacherComment());
        response.setStatus(achievement.getStatus());
        response.setIsExcellent(achievement.getIsExcellent());
        response.setExcellenceReason(achievement.getExcellenceReason());
        response.setSubmitTime(achievement.getSubmitTime());
        response.setEvaluateTime(achievement.getEvaluateTime());
        
        // 获取文档列表
        LambdaQueryWrapper<AchievementDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AchievementDocument::getAchievementId, achievement.getId());
        List<AchievementDocument> documents = documentMapper.selectList(wrapper);
        
        List<AchievementResponse.DocumentInfo> documentInfos = documents.stream()
                .map(doc -> {
                    AchievementResponse.DocumentInfo info = new AchievementResponse.DocumentInfo();
                    info.setId(doc.getId());
                    info.setType(doc.getType());
                    info.setTypeName(doc.getTypeName());
                    info.setName(doc.getName());
                    info.setUrl(doc.getUrl());
                    info.setSize(doc.getSize());
                    info.setUploadTime(doc.getUploadTime());
                    return info;
                })
                .collect(Collectors.toList());
        
        response.setDocuments(documentInfos);
        
        return response;
    }
}
