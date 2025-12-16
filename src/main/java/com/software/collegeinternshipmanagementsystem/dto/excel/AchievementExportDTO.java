package com.software.collegeinternshipmanagementsystem.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 成果导出DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AchievementExportDTO {
    
    @ExcelProperty("成果ID")
    @ColumnWidth(20)
    private String achievementId;
    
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
    
    @ExcelProperty("成果标题")
    @ColumnWidth(30)
    private String title;
    
    @ExcelProperty("过程表现分")
    @ColumnWidth(15)
    private Integer processScore;
    
    @ExcelProperty("成果质量分")
    @ColumnWidth(15)
    private Integer achievementScore;
    
    @ExcelProperty("最终成绩")
    @ColumnWidth(15)
    private Integer finalScore;
    
    @ExcelProperty("等级")
    @ColumnWidth(10)
    private String level;
    
    @ExcelProperty("是否优秀")
    @ColumnWidth(10)
    private String isExcellent;
    
    @ExcelProperty("提交时间")
    @ColumnWidth(20)
    private String submitTime;
    
    @ExcelProperty("评价时间")
    @ColumnWidth(20)
    private String evaluateTime;
}
