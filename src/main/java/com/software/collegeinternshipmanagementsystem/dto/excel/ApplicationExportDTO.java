package com.software.collegeinternshipmanagementsystem.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 申报导出DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationExportDTO {
    
    @ExcelProperty("申报ID")
    @ColumnWidth(20)
    private String applicationId;
    
    @ExcelProperty("学生姓名")
    @ColumnWidth(15)
    private String studentName;
    
    @ExcelProperty("学号")
    @ColumnWidth(15)
    private String studentId;
    
    @ExcelProperty("学院")
    @ColumnWidth(20)
    private String college;
    
    @ExcelProperty("专业")
    @ColumnWidth(20)
    private String major;
    
    @ExcelProperty("企业名称")
    @ColumnWidth(30)
    private String companyName;
    
    @ExcelProperty("行业")
    @ColumnWidth(15)
    private String industry;
    
    @ExcelProperty("实习岗位")
    @ColumnWidth(20)
    private String position;
    
    @ExcelProperty("开始日期")
    @ColumnWidth(15)
    private String startDate;
    
    @ExcelProperty("结束日期")
    @ColumnWidth(15)
    private String endDate;
    
    @ExcelProperty("状态")
    @ColumnWidth(20)
    private String status;
    
    @ExcelProperty("申报时间")
    @ColumnWidth(20)
    private String createTime;
}
