-- =============================================
-- 高校实习管理系统数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `college_internship_system` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `college_internship_system`;

-- =============================================
-- 1. 用户表 (user)
-- =============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `role` VARCHAR(20) NOT NULL COMMENT '角色: student/teacher/admin',
  `student_id` VARCHAR(50) COMMENT '学号',
  `teacher_id` VARCHAR(50) COMMENT '工号',
  `college` VARCHAR(100) COMMENT '学院',
  `major` VARCHAR(100) COMMENT '专业',
  `grade` VARCHAR(10) COMMENT '年级',
  `class_name` VARCHAR(50) COMMENT '班级',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `avatar` VARCHAR(500) COMMENT '头像URL',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  INDEX idx_username (username),
  INDEX idx_student_id (student_id),
  INDEX idx_teacher_id (teacher_id),
  INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 学院表 (college)
-- =============================================
DROP TABLE IF EXISTS `college`;
CREATE TABLE `college` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `college_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '学院ID',
  `college_name` VARCHAR(100) NOT NULL COMMENT '学院名称',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学院表';

-- =============================================
-- 3. 专业表 (major)
-- =============================================
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `major_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '专业ID',
  `major_name` VARCHAR(100) NOT NULL COMMENT '专业名称',
  `college_id` VARCHAR(50) NOT NULL COMMENT '学院ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_college_id (college_id),
  INDEX idx_major_id (major_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专业表';

-- =============================================
-- 4. 实习申报表 (internship_application)
-- =============================================
DROP TABLE IF EXISTS `internship_application`;
CREATE TABLE `internship_application` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `application_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
  `industry` VARCHAR(50) NOT NULL COMMENT '行业',
  `company_address` VARCHAR(500) NOT NULL COMMENT '企业地址',
  `contact_person` VARCHAR(50) NOT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `position` VARCHAR(100) NOT NULL COMMENT '实习岗位',
  `start_date` DATE NOT NULL COMMENT '开始日期',
  `end_date` DATE NOT NULL COMMENT '结束日期',
  `work_content` TEXT COMMENT '工作内容',
  `status` VARCHAR(50) NOT NULL COMMENT '状态: draft/pending_teacher_review/teacher_rejected/pending_admin_review/admin_rejected/approved/cancelled',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  INDEX idx_student_id (student_id),
  INDEX idx_status (status),
  INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实习申报表';

-- =============================================
-- 5. 申报文档表 (application_document)
-- =============================================
DROP TABLE IF EXISTS `application_document`;
CREATE TABLE `application_document` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `type` VARCHAR(50) NOT NULL COMMENT '文档类型: agreement/commitment/other',
  `type_name` VARCHAR(50) COMMENT '类型名称',
  `name` VARCHAR(200) NOT NULL COMMENT '文件名',
  `url` VARCHAR(500) NOT NULL COMMENT '文件URL',
  `size` BIGINT COMMENT '文件大小(字节)',
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='申报文档表';

-- =============================================
-- 6. 审核历史表 (review_history)
-- =============================================
DROP TABLE IF EXISTS `review_history`;
CREATE TABLE `review_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `reviewer_id` BIGINT NOT NULL COMMENT '审核人ID',
  `reviewer_name` VARCHAR(50) COMMENT '审核人姓名',
  `role` VARCHAR(20) COMMENT '审核人角色: teacher/admin',
  `action` VARCHAR(50) NOT NULL COMMENT '操作: approve/reject',
  `comment` TEXT COMMENT '审核意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_application_id (application_id),
  INDEX idx_reviewer_id (reviewer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审核历史表';

-- =============================================
-- 7. 打卡记录表 (checkin)
-- =============================================
DROP TABLE IF EXISTS `checkin`;
CREATE TABLE `checkin` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `checkin_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '打卡ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `checkin_time` DATETIME NOT NULL COMMENT '打卡时间',
  `latitude` DECIMAL(10,7) COMMENT '纬度',
  `longitude` DECIMAL(10,7) COMMENT '经度',
  `address` VARCHAR(500) COMMENT '地址',
  `photos` TEXT COMMENT '照片URLs(JSON数组)',
  `status` VARCHAR(20) DEFAULT 'normal' COMMENT '状态: normal/abnormal',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_application_id (application_id),
  INDEX idx_student_id (student_id),
  INDEX idx_checkin_time (checkin_time),
  INDEX idx_checkin_id (checkin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='打卡记录表';

-- =============================================
-- 8. 实习日志表 (diary)
-- =============================================
DROP TABLE IF EXISTS `diary`;
CREATE TABLE `diary` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `diary_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '日志ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `type` VARCHAR(20) NOT NULL COMMENT '类型: daily/weekly/monthly',
  `date` DATE NOT NULL COMMENT '日期',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `work_content` TEXT COMMENT '工作内容',
  `gains` TEXT COMMENT '收获',
  `problems` TEXT COMMENT '问题',
  `attachments` TEXT COMMENT '附件(JSON数组)',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/reviewed',
  `teacher_comment` TEXT COMMENT '教师评语',
  `score` INT COMMENT '评分(0-100)',
  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `review_time` DATETIME COMMENT '批阅时间',
  INDEX idx_application_id (application_id),
  INDEX idx_student_id (student_id),
  INDEX idx_status (status),
  INDEX idx_diary_id (diary_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实习日志表';

-- =============================================
-- 9. 异常预警表 (warning)
-- =============================================
DROP TABLE IF EXISTS `warning`;
CREATE TABLE `warning` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `warning_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '预警ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `type` VARCHAR(20) NOT NULL COMMENT '类型: absent/overdue',
  `description` VARCHAR(500) COMMENT '描述',
  `level` VARCHAR(20) COMMENT '级别: low/medium/high',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/handled',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_comment` TEXT COMMENT '处理意见',
  `handle_time` DATETIME COMMENT '处理时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_student_id (student_id),
  INDEX idx_application_id (application_id),
  INDEX idx_status (status),
  INDEX idx_warning_id (warning_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='异常预警表';

-- =============================================
-- 10. 实习成果表 (achievement)
-- =============================================
DROP TABLE IF EXISTS `achievement`;
CREATE TABLE `achievement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `achievement_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '成果ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `summary` TEXT COMMENT '摘要',
  `self_attendance` INT COMMENT '自评-出勤(0-100)',
  `self_ability` INT COMMENT '自评-能力(0-100)',
  `self_attitude` INT COMMENT '自评-态度(0-100)',
  `self_overall` INT COMMENT '自评-综合(0-100)',
  `self_comment` TEXT COMMENT '自评意见',
  `process_score` INT COMMENT '过程表现分(0-100)',
  `achievement_score` INT COMMENT '成果质量分(0-100)',
  `final_score` INT COMMENT '最终成绩(0-100)',
  `level` VARCHAR(20) COMMENT '等级: excellent/good/pass/fail',
  `teacher_comment` TEXT COMMENT '教师评语',
  `status` VARCHAR(20) DEFAULT 'submitted' COMMENT '状态: submitted/evaluated',
  `is_excellent` TINYINT DEFAULT 0 COMMENT '是否优秀: 0-否, 1-是',
  `excellence_reason` TEXT COMMENT '优秀理由',
  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `evaluate_time` DATETIME COMMENT '评价时间',
  INDEX idx_student_id (student_id),
  INDEX idx_application_id (application_id),
  INDEX idx_status (status),
  INDEX idx_is_excellent (is_excellent),
  INDEX idx_achievement_id (achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实习成果表';

-- =============================================
-- 11. 成果文档表 (achievement_document)
-- =============================================
DROP TABLE IF EXISTS `achievement_document`;
CREATE TABLE `achievement_document` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `achievement_id` BIGINT NOT NULL COMMENT '成果ID',
  `type` VARCHAR(50) NOT NULL COMMENT '文档类型: report/summary/other',
  `type_name` VARCHAR(50) COMMENT '类型名称',
  `name` VARCHAR(200) NOT NULL COMMENT '文件名',
  `url` VARCHAR(500) NOT NULL COMMENT '文件URL',
  `size` BIGINT COMMENT '文件大小(字节)',
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  INDEX idx_achievement_id (achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成果文档表';

-- =============================================
-- 12. 通知表 (notification)
-- =============================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `notification_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` VARCHAR(50) NOT NULL COMMENT '类型: system/review/warning',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `status` VARCHAR(20) DEFAULT 'unread' COMMENT '状态: unread/read',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_notification_id (notification_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- =============================================
-- 13. 教师权限表 (teacher_permission)
-- =============================================
DROP TABLE IF EXISTS `teacher_permission`;
CREATE TABLE `teacher_permission` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
  `managed_colleges` TEXT COMMENT '管理学院(JSON数组)',
  `managed_majors` TEXT COMMENT '管理专业(JSON数组)',
  `permissions` TEXT COMMENT '权限列表(JSON数组)',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师权限表';

-- =============================================
-- 14. 系统配置表 (system_config)
-- =============================================
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `config_key` VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值(JSON)',
  `description` VARCHAR(500) COMMENT '描述',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- =============================================
-- 15. 操作日志表 (operation_log)
-- =============================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `operation` VARCHAR(100) COMMENT '操作',
  `method` VARCHAR(200) COMMENT '方法名',
  `params` TEXT COMMENT '参数',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user_id (user_id),
  INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
