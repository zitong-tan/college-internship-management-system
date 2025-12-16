package com.software.collegeinternshipmanagementsystem.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统计数据导出DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsExportDTO {
    
    @ExcelProperty("学院")
    @ColumnWidth(20)
    private String collegeName;
    
    @ExcelProperty("专业")
    @ColumnWidth(20)
    private String majorName;
    
    @ExcelProperty("申报总数")
    @ColumnWidth(12)
    private Long totalApplications;
    
    @ExcelProperty("通过数")
    @ColumnWidth(12)
    private Long approvedCount;
    
    @ExcelProperty("进行中数")
    @ColumnWidth(12)
    private Long ongoingCount;
    
    @ExcelProperty("已完成数")
    @ColumnWidth(12)
    private Long completedCount;
    
    @ExcelProperty("成果总数")
    @ColumnWidth(12)
    private Long totalAchievements;
    
    @ExcelProperty("优秀成果数")
    @ColumnWidth(12)
    private Long excellentCount;
    
    @ExcelProperty("平均成绩")
    @ColumnWidth(12)
    private Double averageScore;
    
    @ExcelProperty("通过率(%)")
    @ColumnWidth(12)
    private Double approvalRate;
}
