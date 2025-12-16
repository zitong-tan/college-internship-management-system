package com.software.collegeinternshipmanagementsystem.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 打卡列表响应DTO(含统计)
 */
@Data
public class CheckinListResponse {
    
    private List<CheckinResponse> checkins;
    
    private CheckinStatistics statistics;
    
    @Data
    public static class CheckinStatistics {
        private Integer totalCount;
        private Integer normalCount;
        private Integer abnormalCount;
        private Integer consecutiveDays;
    }
}
