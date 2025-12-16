package com.software.collegeinternshipmanagementsystem.mapper;

import com.software.collegeinternshipmanagementsystem.dto.response.CollegeStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.MajorStatisticsResponse;
import com.software.collegeinternshipmanagementsystem.dto.response.TrendDataResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 统计数据Mapper
 */
@Mapper
public interface StatisticsMapper {
    
    /**
     * 统计总申报数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0")
    Long countTotalApplications();
    
    /**
     * 统计待审核数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0 AND status IN ('pending_teacher_review', 'pending_admin_review')")
    Long countPendingReview();
    
    /**
     * 统计已通过数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0 AND status = 'approved'")
    Long countApproved();
    
    /**
     * 统计已拒绝数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0 AND status IN ('teacher_rejected', 'admin_rejected')")
    Long countRejected();
    
    /**
     * 统计进行中实习数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0 AND status = 'approved' AND start_date <= CURDATE() AND end_date >= CURDATE()")
    Long countOngoing();
    
    /**
     * 统计已完成实习数
     */
    @Select("SELECT COUNT(*) FROM internship_application WHERE deleted = 0 AND status = 'approved' AND end_date < CURDATE()")
    Long countCompleted();
    
    /**
     * 统计总成果数
     */
    @Select("SELECT COUNT(*) FROM achievement")
    Long countTotalAchievements();
    
    /**
     * 统计优秀成果数
     */
    @Select("SELECT COUNT(*) FROM achievement WHERE is_excellent = 1")
    Long countExcellentAchievements();
    
    /**
     * 统计状态分布
     */
    @Select("SELECT status, COUNT(*) as count FROM internship_application WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> getStatusDistribution();
    
    /**
     * 统计成绩分布
     */
    @Select("SELECT level, COUNT(*) as count FROM achievement WHERE level IS NOT NULL GROUP BY level")
    List<Map<String, Object>> getScoreDistribution();
    
    /**
     * 计算平均成绩
     */
    @Select("SELECT AVG(final_score) FROM achievement WHERE final_score IS NOT NULL")
    Double getAverageScore();
    
    /**
     * 按学院统计
     */
    @Select("<script>" +
            "SELECT " +
            "  u.college as collegeName, " +
            "  COUNT(DISTINCT ia.id) as totalApplications, " +
            "  SUM(CASE WHEN ia.status = 'approved' THEN 1 ELSE 0 END) as approvedCount, " +
            "  SUM(CASE WHEN ia.status = 'approved' AND ia.start_date &lt;= CURDATE() AND ia.end_date &gt;= CURDATE() THEN 1 ELSE 0 END) as ongoingCount, " +
            "  SUM(CASE WHEN ia.status = 'approved' AND ia.end_date &lt; CURDATE() THEN 1 ELSE 0 END) as completedCount, " +
            "  COUNT(DISTINCT a.id) as totalAchievements, " +
            "  SUM(CASE WHEN a.is_excellent = 1 THEN 1 ELSE 0 END) as excellentCount, " +
            "  AVG(a.final_score) as averageScore " +
            "FROM user u " +
            "LEFT JOIN internship_application ia ON u.id = ia.student_id AND ia.deleted = 0 " +
            "LEFT JOIN achievement a ON ia.id = a.application_id " +
            "WHERE u.role = 'student' AND u.deleted = 0 " +
            "<if test='college != null and college != \"\"'>" +
            "  AND u.college = #{college} " +
            "</if>" +
            "GROUP BY u.college " +
            "ORDER BY totalApplications DESC" +
            "</script>")
    List<CollegeStatisticsResponse> getCollegeStatistics(@Param("college") String college);
    
    /**
     * 按专业统计
     */
    @Select("<script>" +
            "SELECT " +
            "  u.college as collegeName, " +
            "  u.major as majorName, " +
            "  COUNT(DISTINCT ia.id) as totalApplications, " +
            "  SUM(CASE WHEN ia.status = 'approved' THEN 1 ELSE 0 END) as approvedCount, " +
            "  SUM(CASE WHEN ia.status = 'approved' AND ia.start_date &lt;= CURDATE() AND ia.end_date &gt;= CURDATE() THEN 1 ELSE 0 END) as ongoingCount, " +
            "  SUM(CASE WHEN ia.status = 'approved' AND ia.end_date &lt; CURDATE() THEN 1 ELSE 0 END) as completedCount, " +
            "  COUNT(DISTINCT a.id) as totalAchievements, " +
            "  SUM(CASE WHEN a.is_excellent = 1 THEN 1 ELSE 0 END) as excellentCount, " +
            "  AVG(a.final_score) as averageScore " +
            "FROM user u " +
            "LEFT JOIN internship_application ia ON u.id = ia.student_id AND ia.deleted = 0 " +
            "LEFT JOIN achievement a ON ia.id = a.application_id " +
            "WHERE u.role = 'student' AND u.deleted = 0 " +
            "<if test='college != null and college != \"\"'>" +
            "  AND u.college = #{college} " +
            "</if>" +
            "<if test='major != null and major != \"\"'>" +
            "  AND u.major = #{major} " +
            "</if>" +
            "GROUP BY u.college, u.major " +
            "ORDER BY totalApplications DESC" +
            "</script>")
    List<MajorStatisticsResponse> getMajorStatistics(@Param("college") String college, @Param("major") String major);
    
    /**
     * 获取趋势数据
     */
    @Select("<script>" +
            "SELECT " +
            "  YEAR(ia.create_time) as year, " +
            "  COUNT(DISTINCT ia.id) as totalApplications, " +
            "  SUM(CASE WHEN ia.status = 'approved' THEN 1 ELSE 0 END) as approvedCount, " +
            "  SUM(CASE WHEN ia.status = 'approved' AND ia.end_date &lt; CURDATE() THEN 1 ELSE 0 END) as completedCount, " +
            "  COUNT(DISTINCT a.id) as totalAchievements, " +
            "  SUM(CASE WHEN a.is_excellent = 1 THEN 1 ELSE 0 END) as excellentCount, " +
            "  AVG(a.final_score) as averageScore " +
            "FROM internship_application ia " +
            "LEFT JOIN achievement a ON ia.id = a.application_id " +
            "WHERE ia.deleted = 0 " +
            "<if test='startYear != null'>" +
            "  AND YEAR(ia.create_time) &gt;= #{startYear} " +
            "</if>" +
            "<if test='endYear != null'>" +
            "  AND YEAR(ia.create_time) &lt;= #{endYear} " +
            "</if>" +
            "GROUP BY YEAR(ia.create_time) " +
            "ORDER BY year DESC" +
            "</script>")
    List<TrendDataResponse> getTrendData(@Param("startYear") Integer startYear, @Param("endYear") Integer endYear);
    
    /**
     * 获取申报导出数据
     */
    @Select("<script>" +
            "SELECT " +
            "  ia.application_id, " +
            "  u.real_name as studentName, " +
            "  u.student_id, " +
            "  u.college, " +
            "  u.major, " +
            "  ia.company_name, " +
            "  ia.industry, " +
            "  ia.position, " +
            "  ia.start_date, " +
            "  ia.end_date, " +
            "  ia.status, " +
            "  ia.create_time " +
            "FROM internship_application ia " +
            "LEFT JOIN user u ON ia.student_id = u.id " +
            "WHERE ia.deleted = 0 " +
            "<if test='college != null and college != \"\"'>" +
            "  AND u.college = #{college} " +
            "</if>" +
            "<if test='major != null and major != \"\"'>" +
            "  AND u.major = #{major} " +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            "  AND ia.status = #{status} " +
            "</if>" +
            "ORDER BY ia.create_time DESC" +
            "</script>")
    List<Map<String, Object>> getApplicationExportData(@Param("college") String college, 
                                                        @Param("major") String major, 
                                                        @Param("status") String status);
    
    /**
     * 获取成果导出数据
     */
    @Select("<script>" +
            "SELECT " +
            "  a.achievement_id, " +
            "  u.real_name as studentName, " +
            "  u.student_id, " +
            "  u.college, " +
            "  u.major, " +
            "  a.title, " +
            "  a.process_score, " +
            "  a.achievement_score, " +
            "  a.final_score, " +
            "  a.level, " +
            "  a.is_excellent, " +
            "  a.submit_time, " +
            "  a.evaluate_time " +
            "FROM achievement a " +
            "LEFT JOIN internship_application ia ON a.application_id = ia.id " +
            "LEFT JOIN user u ON ia.student_id = u.id " +
            "WHERE 1=1 " +
            "<if test='college != null and college != \"\"'>" +
            "  AND u.college = #{college} " +
            "</if>" +
            "<if test='major != null and major != \"\"'>" +
            "  AND u.major = #{major} " +
            "</if>" +
            "ORDER BY a.submit_time DESC" +
            "</script>")
    List<Map<String, Object>> getAchievementExportData(@Param("college") String college, 
                                                        @Param("major") String major);
}
