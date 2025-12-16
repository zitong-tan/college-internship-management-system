package com.software.collegeinternshipmanagementsystem.service;

import com.software.collegeinternshipmanagementsystem.dto.request.CheckinRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinListResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.CheckinResponse;

/**
 * 打卡服务接口
 */
public interface CheckinService {
    
    /**
     * 提交打卡
     */
    CheckinResponse submitCheckin(CheckinRequest request, Long studentId);
    
    /**
     * 获取打卡列表(含统计)
     */
    CheckinListResponse getCheckinList(Long applicationId, Long studentId);
}
