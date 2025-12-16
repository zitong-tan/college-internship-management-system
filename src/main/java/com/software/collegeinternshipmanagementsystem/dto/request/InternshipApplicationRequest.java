package com.software.collegeinternshipmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 实习申报请求DTO
 */
@Data
public class InternshipApplicationRequest {
    
    @NotBlank(message = "企业名称不能为空")
    private String companyName;
    
    @NotBlank(message = "行业不能为空")
    private String industry;
    
    @NotBlank(message = "企业地址不能为空")
    private String companyAddress;
    
    @NotBlank(message = "联系人不能为空")
    private String contactPerson;
    
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
    
    @NotBlank(message = "实习岗位不能为空")
    private String position;
    
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    private String workContent;
    
    private List<DocumentInfo> documents;
    
    @Data
    public static class DocumentInfo {
        private String type;
        private String typeName;
        private String name;
        private String url;
    }
}
