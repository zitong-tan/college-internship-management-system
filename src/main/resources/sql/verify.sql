-- =============================================
-- 数据库验证脚本
-- =============================================

USE `college_internship_system`;

-- 查看所有表
SHOW TABLES;

-- 统计表数量
SELECT COUNT(*) AS table_count 
FROM information_schema.tables 
WHERE table_schema = 'college_internship_system';

-- 查看各表的记录数
SELECT 
    'user' AS table_name, COUNT(*) AS record_count FROM `user`
UNION ALL
SELECT 'college', COUNT(*) FROM `college`
UNION ALL
SELECT 'major', COUNT(*) FROM `major`
UNION ALL
SELECT 'internship_application', COUNT(*) FROM `internship_application`
UNION ALL
SELECT 'application_document', COUNT(*) FROM `application_document`
UNION ALL
SELECT 'review_history', COUNT(*) FROM `review_history`
UNION ALL
SELECT 'checkin', COUNT(*) FROM `checkin`
UNION ALL
SELECT 'diary', COUNT(*) FROM `diary`
UNION ALL
SELECT 'warning', COUNT(*) FROM `warning`
UNION ALL
SELECT 'achievement', COUNT(*) FROM `achievement`
UNION ALL
SELECT 'achievement_document', COUNT(*) FROM `achievement_document`
UNION ALL
SELECT 'notification', COUNT(*) FROM `notification`
UNION ALL
SELECT 'teacher_permission', COUNT(*) FROM `teacher_permission`
UNION ALL
SELECT 'system_config', COUNT(*) FROM `system_config`
UNION ALL
SELECT 'operation_log', COUNT(*) FROM `operation_log`;

-- 验证用户数据
SELECT role, COUNT(*) AS count 
FROM `user` 
GROUP BY role;

-- 验证学院和专业数据
SELECT c.college_name, COUNT(m.id) AS major_count
FROM `college` c
LEFT JOIN `major` m ON c.college_id = m.college_id
GROUP BY c.college_id, c.college_name;
