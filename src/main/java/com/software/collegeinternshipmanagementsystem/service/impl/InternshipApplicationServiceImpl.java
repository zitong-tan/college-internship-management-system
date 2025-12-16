package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.software.collegeinternshipmanagementsystem.common.PageResult;
import com.software.collegeinternshipmanagementsystem.dto.request.InternshipApplicationRequest;
import com.software.collegeinternshipmanagementsystem.dto.request.PageRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.InternshipApplicationResponse;
import com.software.collegeinternshipmanagementsystem.entity.ApplicationDocument;
import com.software.collegeinternshipmanagementsystem.entity.InternshipApplication;
import com.software.collegeinternshipmanagementsystem.entity.User;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.ApplicationDocumentMapper;
import com.software.collegeinternshipmanagementsystem.mapper.InternshipApplicationMapper;
import com.software.collegeinternshipmanagementsystem.mapper.UserMapper;
import com.software.collegeinternshipmanagementsystem.service.InternshipApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 实习申报服务实现
 */
@Service
@RequiredArgsConstructor
public class InternshipApplicationServiceImpl implements InternshipApplicationService {
    
    private final InternshipApplicationMapper applicationMapper;
    private final ApplicationDocumentMapper documentMapper;
    private final UserMapper userMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public InternshipApplicationResponse createApplication(InternshipApplicationRequest request, Long studentId) {
        // 验证学生是否存在
        User student = userMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 验证日期
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(ErrorCode.DATA_INVALID.getCode(), "结束日期不能早于开始日期");
        }
        
        // 创建申报记录
        InternshipApplication application = new InternshipApplication();
        application.setApplicationId(generateApplicationId());
        application.setStudentId(studentId);
        application.setCompanyName(request.getCompanyName());
        application.setIndustry(request.getIndustry());
        application.setCompanyAddress(request.getCompanyAddress());
        application.setContactPerson(request.getContactPerson());
        application.setContactPhone(request.getContactPhone());
        application.setPosition(request.getPosition());
        application.setStartDate(request.getStartDate());
        application.setEndDate(request.getEndDate());
        application.setWorkContent(request.getWorkContent());
        application.setStatus("pending_teacher_review");
        
        applicationMapper.insert(application);
        
        // 保存文档关联
        if (request.getDocuments() != null && !request.getDocuments().isEmpty()) {
            saveDocuments(application.getId(), request.getDocuments());
        }
        
        // 返回响应
        return getApplicationById(application.getId(), studentId);
    }
    
    @Override
    public InternshipApplicationResponse getApplicationById(Long id, Long userId) {
        InternshipApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证权限：只能查看自己的申报
        if (!application.getStudentId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        return convertToResponse(application);
    }
    
    @Override
    public PageResult<InternshipApplicationResponse> getApplicationList(PageRequest pageRequest, Long studentId) {
        Page<InternshipApplication> page = new Page<>(pageRequest.getCurrent(), pageRequest.getSize());
        
        LambdaQueryWrapper<InternshipApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InternshipApplication::getStudentId, studentId)
               .orderByDesc(InternshipApplication::getCreateTime);
        
        IPage<InternshipApplication> result = applicationMapper.selectPage(page, wrapper);
        
        List<InternshipApplicationResponse> responseList = result.getRecords().stream()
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
    public InternshipApplicationResponse updateApplication(Long id, InternshipApplicationRequest request, Long studentId) {
        InternshipApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证权限
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 验证状态：只有草稿或被拒绝的申报可以修改
        if (!"draft".equals(application.getStatus()) && 
            !"teacher_rejected".equals(application.getStatus()) &&
            !"admin_rejected".equals(application.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_MODIFIABLE);
        }
        
        // 验证日期
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(ErrorCode.DATA_INVALID.getCode(), "结束日期不能早于开始日期");
        }
        
        // 更新申报信息
        application.setCompanyName(request.getCompanyName());
        application.setIndustry(request.getIndustry());
        application.setCompanyAddress(request.getCompanyAddress());
        application.setContactPerson(request.getContactPerson());
        application.setContactPhone(request.getContactPhone());
        application.setPosition(request.getPosition());
        application.setStartDate(request.getStartDate());
        application.setEndDate(request.getEndDate());
        application.setWorkContent(request.getWorkContent());
        
        applicationMapper.updateById(application);
        
        // 更新文档关联
        if (request.getDocuments() != null) {
            // 删除旧文档
            LambdaQueryWrapper<ApplicationDocument> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ApplicationDocument::getApplicationId, application.getId());
            documentMapper.delete(wrapper);
            
            // 保存新文档
            if (!request.getDocuments().isEmpty()) {
                saveDocuments(application.getId(), request.getDocuments());
            }
        }
        
        return getApplicationById(id, studentId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelApplication(Long id, Long studentId) {
        InternshipApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        // 验证权限
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        
        // 更新状态为已撤销
        application.setStatus("cancelled");
        applicationMapper.updateById(application);
    }
    
    /**
     * 生成申报ID
     */
    private String generateApplicationId() {
        return "APP" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 保存文档关联
     */
    private void saveDocuments(Long applicationId, List<InternshipApplicationRequest.DocumentInfo> documents) {
        for (InternshipApplicationRequest.DocumentInfo doc : documents) {
            ApplicationDocument document = new ApplicationDocument();
            document.setApplicationId(applicationId);
            document.setType(doc.getType());
            document.setTypeName(doc.getTypeName());
            document.setName(doc.getName());
            document.setUrl(doc.getUrl());
            document.setUploadTime(LocalDateTime.now());
            documentMapper.insert(document);
        }
    }
    
    /**
     * 转换为响应对象
     */
    private InternshipApplicationResponse convertToResponse(InternshipApplication application) {
        InternshipApplicationResponse response = new InternshipApplicationResponse();
        response.setId(application.getId());
        response.setApplicationId(application.getApplicationId());
        response.setStudentId(application.getStudentId());
        
        // 获取学生姓名
        User student = userMapper.selectById(application.getStudentId());
        if (student != null) {
            response.setStudentName(student.getRealName());
        }
        
        response.setCompanyName(application.getCompanyName());
        response.setIndustry(application.getIndustry());
        response.setCompanyAddress(application.getCompanyAddress());
        response.setContactPerson(application.getContactPerson());
        response.setContactPhone(application.getContactPhone());
        response.setPosition(application.getPosition());
        response.setStartDate(application.getStartDate());
        response.setEndDate(application.getEndDate());
        response.setWorkContent(application.getWorkContent());
        response.setStatus(application.getStatus());
        response.setCreateTime(application.getCreateTime());
        response.setUpdateTime(application.getUpdateTime());
        
        // 获取文档列表
        LambdaQueryWrapper<ApplicationDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApplicationDocument::getApplicationId, application.getId());
        List<ApplicationDocument> documents = documentMapper.selectList(wrapper);
        
        List<InternshipApplicationResponse.DocumentInfo> documentInfos = documents.stream()
                .map(doc -> {
                    InternshipApplicationResponse.DocumentInfo info = new InternshipApplicationResponse.DocumentInfo();
                    info.setId(doc.getId());
                    info.setType(doc.getType());
                    info.setTypeName(doc.getTypeName());
                    info.setName(doc.getName());
                    info.setUrl(doc.getUrl());
                    info.setUploadTime(doc.getUploadTime());
                    return info;
                })
                .collect(Collectors.toList());
        
        response.setDocuments(documentInfos);
        
        return response;
    }
}
