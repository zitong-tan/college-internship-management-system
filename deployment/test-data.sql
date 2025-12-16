-- =============================================
-- 高校实习管理系统 - 测试数据导入脚本
-- 版本: 1.0.0
-- 说明: 此脚本用于导入测试数据,方便开发和测试
-- 警告: 仅用于开发和测试环境,不要在生产环境执行
-- =============================================

USE `college_internship_system`;

-- =============================================
-- 1. 插入测试教师用户
-- 密码: teacher123 (明文存储)
-- =============================================
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `teacher_id`, `college`, `email`, `phone`, `status`) VALUES
('teacher_cs01', 'teacher123', '张教授', 'teacher', 'T100001', '计算机科学与技术学院', 'zhang@university.edu.cn', '13800000001', 'active'),
('teacher_cs02', 'teacher123', '李老师', 'teacher', 'T100002', '计算机科学与技术学院', 'li@university.edu.cn', '13800000002', 'active'),
('teacher_ee01', 'teacher123', '王教授', 'teacher', 'T200001', '电子工程学院', 'wang@university.edu.cn', '13800000003', 'active'),
('teacher_ba01', 'teacher123', '赵老师', 'teacher', 'T300001', '商学院', 'zhao@university.edu.cn', '13800000004', 'active'),
('teacher_se01', 'teacher123', '刘教授', 'teacher', 'T400001', '软件学院', 'liu@university.edu.cn', '13800000005', 'active');

-- =============================================
-- 2. 插入测试学生用户
-- 密码: student123 (明文存储)
-- =============================================
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `student_id`, `college`, `major`, `grade`, `class_name`, `email`, `phone`, `status`) VALUES
-- 计算机学院学生
('student001', 'student123', '陈小明', 'student', '2021001001', '计算机科学与技术学院', '计算机科学与技术', '2021', '计科2101', 'chen@student.edu.cn', '13900000001', 'active'),
('student002', 'student123', '刘小红', 'student', '2021001002', '计算机科学与技术学院', '计算机科学与技术', '2021', '计科2101', 'liu@student.edu.cn', '13900000002', 'active'),
('student003', 'student123', '杨小强', 'student', '2021001003', '计算机科学与技术学院', '网络工程', '2021', '网工2101', 'yang@student.edu.cn', '13900000003', 'active'),
('student004', 'student123', '周小丽', 'student', '2021001004', '计算机科学与技术学院', '信息安全', '2021', '信安2101', 'zhou@student.edu.cn', '13900000004', 'active'),
-- 电子工程学院学生
('student005', 'student123', '吴小军', 'student', '2021002001', '电子工程学院', '电子信息工程', '2021', '电信2101', 'wu@student.edu.cn', '13900000005', 'active'),
('student006', 'student123', '郑小芳', 'student', '2021002002', '电子工程学院', '通信工程', '2021', '通信2101', 'zheng@student.edu.cn', '13900000006', 'active'),
-- 商学院学生
('student007', 'student123', '孙小伟', 'student', '2021003001', '商学院', '工商管理', '2021', '工商2101', 'sun@student.edu.cn', '13900000007', 'active'),
('student008', 'student123', '马小玲', 'student', '2021003002', '商学院', '市场营销', '2021', '营销2101', 'ma@student.edu.cn', '13900000008', 'active'),
-- 软件学院学生
('student009', 'student123', '林小峰', 'student', '2021004001', '软件学院', '软件工程', '2021', '软工2101', 'lin@student.edu.cn', '13900000009', 'active'),
('student010', 'student123', '黄小梅', 'student', '2021004002', '软件学院', '软件工程', '2021', '软工2101', 'huang@student.edu.cn', '13900000010', 'active'),
-- 2022级学生
('student011', 'student123', '赵小龙', 'student', '2022001001', '计算机科学与技术学院', '计算机科学与技术', '2022', '计科2201', 'zhao2@student.edu.cn', '13900000011', 'active'),
('student012', 'student123', '钱小燕', 'student', '2022001002', '人工智能学院', '人工智能', '2022', 'AI2201', 'qian@student.edu.cn', '13900000012', 'active'),
('student013', 'student123', '孙小涛', 'student', '2022002001', '数据科学学院', '数据科学与大数据技术', '2022', '数科2201', 'sun2@student.edu.cn', '13900000013', 'active'),
('student014', 'student123', '李小娟', 'student', '2022002002', '数据科学学院', '统计学', '2022', '统计2201', 'li2@student.edu.cn', '13900000014', 'active'),
('student015', 'student123', '周小刚', 'student', '2022003001', '机械工程学院', '机械设计制造及其自动化', '2022', '机械2201', 'zhou2@student.edu.cn', '13900000015', 'active');

-- =============================================
-- 3. 插入教师权限数据
-- =============================================
INSERT INTO `teacher_permission` (`teacher_id`, `managed_colleges`, `managed_majors`, `permissions`) VALUES
(2, '["计算机科学与技术学院"]', '["计算机科学与技术", "网络工程", "信息安全"]', '["review_application", "review_diary", "evaluate_achievement"]'),
(3, '["计算机科学与技术学院"]', '["计算机科学与技术"]', '["review_application", "review_diary"]'),
(4, '["电子工程学院"]', '["电子信息工程", "通信工程", "自动化"]', '["review_application", "review_diary", "evaluate_achievement"]'),
(5, '["商学院"]', '["工商管理", "市场营销", "会计学", "金融学"]', '["review_application", "review_diary", "evaluate_achievement"]'),
(6, '["软件学院"]', '["软件工程", "数字媒体技术"]', '["review_application", "review_diary", "evaluate_achievement"]');

-- =============================================
-- 4. 插入测试实习申报数据
-- =============================================
INSERT INTO `internship_application` (`application_id`, `student_id`, `company_name`, `industry`, `company_address`, `contact_person`, `contact_phone`, `position`, `start_date`, `end_date`, `work_content`, `status`) VALUES
-- 已批准的申报
('APP2024001', 6, '腾讯科技有限公司', '互联网', '广东省深圳市南山区腾讯大厦', '张经理', '13800138001', 'Java后端开发工程师', '2024-03-01', '2024-06-30', '参与公司核心业务系统开发,负责后端接口设计与实现', 'approved'),
('APP2024002', 7, '阿里巴巴集团', '互联网', '浙江省杭州市余杭区文一西路969号', '李主管', '13800138002', '前端开发工程师', '2024-03-01', '2024-06-30', '负责电商平台前端页面开发和优化', 'approved'),
('APP2024003', 8, '华为技术有限公司', '通信设备', '广东省深圳市龙岗区坂田华为基地', '王工程师', '13800138003', '网络工程师', '2024-03-01', '2024-06-30', '参与5G网络设备测试和维护工作', 'approved'),
-- 待教师审核
('APP2024004', 9, '字节跳动科技有限公司', '互联网', '北京市海淀区知春路甲48号', '赵经理', '13800138004', '算法工程师', '2024-04-01', '2024-07-31', '参与推荐算法研发和优化', 'pending_teacher_review'),
('APP2024005', 10, '百度在线网络技术有限公司', '互联网', '北京市海淀区上地十街10号', '钱主管', '13800138005', '测试工程师', '2024-04-01', '2024-07-31', '负责产品功能测试和自动化测试', 'pending_teacher_review'),
-- 待管理员审核
('APP2024006', 11, '美团', '互联网', '北京市朝阳区望京东路6号', '孙经理', '13800138006', '产品经理助理', '2024-04-01', '2024-07-31', '协助产品经理进行需求分析和产品设计', 'pending_admin_review'),
-- 草稿状态
('APP2024007', 12, '京东集团', '电子商务', '北京市大兴区亦庄经济开发区科创十一街18号', '周经理', '13800138007', '数据分析师', '2024-05-01', '2024-08-31', '负责用户行为数据分析和报表制作', 'draft'),
-- 已拒绝
('APP2024008', 13, '小米科技有限公司', '电子产品', '北京市海淀区西二旗中路33号', '吴经理', '13800138008', 'UI设计师', '2024-03-01', '2024-06-30', '负责移动应用界面设计', 'teacher_rejected'),
-- 更多已批准的申报
('APP2024009', 14, '网易集团', '互联网', '浙江省杭州市滨江区长河路590号', '郑主管', '13800138009', '游戏开发工程师', '2024-03-01', '2024-06-30', '参与手游开发和维护', 'approved'),
('APP2024010', 15, '中国建设银行', '金融', '北京市西城区金融大街25号', '冯经理', '13800138010', '金融科技实习生', '2024-03-01', '2024-06-30', '参与银行数字化转型项目', 'approved'),
('APP2024011', 16, '中兴通讯股份有限公司', '通信设备', '广东省深圳市南山区高新技术产业园', '何工程师', '13800138011', '硬件工程师', '2024-03-01', '2024-06-30', '参与通信设备硬件设计和测试', 'approved'),
('APP2024012', 17, '滴滴出行科技有限公司', '互联网', '北京市海淀区中关村软件园', '许经理', '13800138012', '大数据开发工程师', '2024-03-01', '2024-06-30', '负责数据仓库建设和ETL开发', 'approved');

-- =============================================
-- 5. 插入测试申报文档数据
-- =============================================
INSERT INTO `application_document` (`application_id`, `type`, `type_name`, `name`, `url`, `size`) VALUES
(1, 'agreement', '实习协议', '腾讯实习协议.pdf', 'https://example.com/docs/agreement_001.pdf', 524288),
(1, 'commitment', '承诺书', '实习承诺书.pdf', 'https://example.com/docs/commitment_001.pdf', 262144),
(2, 'agreement', '实习协议', '阿里巴巴实习协议.pdf', 'https://example.com/docs/agreement_002.pdf', 524288),
(2, 'commitment', '承诺书', '实习承诺书.pdf', 'https://example.com/docs/commitment_002.pdf', 262144),
(3, 'agreement', '实习协议', '华为实习协议.pdf', 'https://example.com/docs/agreement_003.pdf', 524288),
(3, 'commitment', '承诺书', '实习承诺书.pdf', 'https://example.com/docs/commitment_003.pdf', 262144);

-- =============================================
-- 6. 插入测试审核历史数据
-- =============================================
INSERT INTO `review_history` (`application_id`, `reviewer_id`, `reviewer_name`, `role`, `action`, `comment`) VALUES
(1, 2, '张教授', 'teacher', 'approve', '申报材料齐全,同意通过'),
(1, 1, '系统管理员', 'admin', 'approve', '审核通过,准予实习'),
(2, 2, '张教授', 'teacher', 'approve', '企业资质良好,同意'),
(2, 1, '系统管理员', 'admin', 'approve', '审核通过'),
(3, 4, '王教授', 'teacher', 'approve', '华为是优质实习单位,同意'),
(3, 1, '系统管理员', 'admin', 'approve', '审核通过'),
(6, 2, '张教授', 'teacher', 'approve', '产品岗位实习内容合理'),
(8, 2, '张教授', 'teacher', 'reject', '实习时间与课程冲突,建议调整后重新申报');

-- =============================================
-- 7. 插入测试打卡记录数据
-- =============================================
INSERT INTO `checkin` (`checkin_id`, `application_id`, `student_id`, `checkin_time`, `latitude`, `longitude`, `address`, `photos`, `status`, `remark`) VALUES
('CHK20240301001', 1, 6, '2024-03-01 09:00:00', 22.5431, 114.0579, '广东省深圳市南山区腾讯大厦', '["https://example.com/photos/checkin_001_1.jpg"]', 'normal', '第一天报到'),
('CHK20240301002', 2, 7, '2024-03-01 09:15:00', 30.2741, 120.1551, '浙江省杭州市余杭区阿里巴巴园区', '["https://example.com/photos/checkin_002_1.jpg"]', 'normal', '入职培训'),
('CHK20240304001', 1, 6, '2024-03-04 09:05:00', 22.5431, 114.0579, '广东省深圳市南山区腾讯大厦', '["https://example.com/photos/checkin_001_2.jpg"]', 'normal', '正常打卡'),
('CHK20240304002', 2, 7, '2024-03-04 09:10:00', 30.2741, 120.1551, '浙江省杭州市余杭区阿里巴巴园区', '["https://example.com/photos/checkin_002_2.jpg"]', 'normal', '正常打卡'),
('CHK20240305001', 1, 6, '2024-03-05 09:00:00', 22.5431, 114.0579, '广东省深圳市南山区腾讯大厦', '["https://example.com/photos/checkin_001_3.jpg"]', 'normal', '正常打卡'),
('CHK20240305002', 2, 7, '2024-03-05 09:20:00', 30.2741, 120.1551, '浙江省杭州市余杭区阿里巴巴园区', '["https://example.com/photos/checkin_002_3.jpg"]', 'normal', '正常打卡');

-- =============================================
-- 8. 插入测试实习日志数据
-- =============================================
INSERT INTO `diary` (`diary_id`, `application_id`, `student_id`, `type`, `date`, `title`, `content`, `work_content`, `gains`, `problems`, `attachments`, `status`, `teacher_comment`, `score`) VALUES
('DIARY20240301001', 1, 6, 'daily', '2024-03-01', '实习第一天', '今天是实习第一天,参加了入职培训', '参加新员工入职培训,了解公司文化和规章制度', '对公司有了初步了解,认识了团队成员', '暂无', '[]', 'reviewed', '记录详细,继续保持', 90),
('DIARY20240304001', 1, 6, 'daily', '2024-03-04', '开始熟悉项目', '开始熟悉项目代码和业务逻辑', '阅读项目文档,搭建开发环境,熟悉代码结构', '学习了Spring Boot框架的使用', '代码量较大,需要时间消化', '[]', 'reviewed', '学习态度认真', 85),
('DIARY20240308001', 1, 6, 'weekly', '2024-03-08', '第一周周报', '第一周主要是学习和熟悉', '完成开发环境搭建,熟悉项目架构,学习业务知识', '掌握了项目的基本架构和开发流程', '对某些业务逻辑还不够清晰', '[]', 'reviewed', '第一周表现良好', 88),
('DIARY20240301002', 2, 7, 'daily', '2024-03-01', '入职第一天', '参加入职培训,领取工作设备', '参加新员工培训,配置开发环境', '了解了公司的前端技术栈', '暂无', '[]', 'reviewed', '很好', 90),
('DIARY20240311001', 1, 6, 'daily', '2024-03-11', '完成第一个任务', '今天完成了第一个开发任务', '开发了一个用户信息查询接口', '学会了如何编写RESTful API', '对数据库查询优化还需要学习', '[]', 'pending', NULL, NULL);

-- =============================================
-- 9. 插入测试预警数据
-- =============================================
INSERT INTO `warning` (`warning_id`, `student_id`, `application_id`, `type`, `description`, `level`, `status`, `handler_id`, `handle_comment`, `handle_time`) VALUES
('WARN20240306001', 13, 8, 'absent', '连续3天未打卡', 'medium', 'handled', 2, '已与学生沟通,学生因病请假', '2024-03-07 10:00:00'),
('WARN20240310001', 12, 7, 'overdue', '日志提交逾期2天', 'low', 'pending', NULL, NULL, NULL);

-- =============================================
-- 10. 插入测试成果数据
-- =============================================
INSERT INTO `achievement` (`achievement_id`, `application_id`, `student_id`, `title`, `summary`, `self_attendance`, `self_ability`, `self_attitude`, `self_overall`, `self_comment`, `process_score`, `achievement_score`, `final_score`, `level`, `teacher_comment`, `status`, `is_excellent`, `excellence_reason`) VALUES
('ACH2024001', 1, 6, '腾讯实习总结报告', '在腾讯为期4个月的实习中,我参与了多个项目的开发工作', 95, 85, 90, 88, '通过这次实习,我的技术能力得到了很大提升', 90, 88, 89, 'excellent', '表现优秀,技术能力强', 'evaluated', 1, '实习期间表现突出,完成多个重要功能开发'),
('ACH2024002', 2, 7, '阿里巴巴前端开发实习总结', '在阿里巴巴实习期间,主要负责电商平台的前端开发', 90, 82, 88, 85, '学到了很多前端开发的最佳实践', 85, 84, 85, 'good', '工作认真负责', 'evaluated', 0, NULL),
('ACH2024003', 3, 8, '华为网络工程实习报告', '在华为实习期间,参与了5G网络设备的测试工作', 88, 80, 85, 82, '对通信技术有了更深入的理解', 82, 80, 81, 'good', '基础扎实,有潜力', 'evaluated', 0, NULL);

-- =============================================
-- 11. 插入测试成果文档数据
-- =============================================
INSERT INTO `achievement_document` (`achievement_id`, `type`, `type_name`, `name`, `url`, `size`) VALUES
(1, 'report', '实习报告', '腾讯实习总结报告.pdf', 'https://example.com/achievements/report_001.pdf', 2097152),
(1, 'summary', '实习总结', '实习心得体会.docx', 'https://example.com/achievements/summary_001.docx', 524288),
(2, 'report', '实习报告', '阿里巴巴实习报告.pdf', 'https://example.com/achievements/report_002.pdf', 1572864),
(3, 'report', '实习报告', '华为实习报告.pdf', 'https://example.com/achievements/report_003.pdf', 1835008);

-- =============================================
-- 12. 插入测试通知数据
-- =============================================
INSERT INTO `notification` (`notification_id`, `user_id`, `type`, `title`, `content`, `status`) VALUES
('NOTIF20240301001', 6, 'review', '实习申报审核通过', '您的实习申报(APP2024001)已通过审核', 'read'),
('NOTIF20240301002', 7, 'review', '实习申报审核通过', '您的实习申报(APP2024002)已通过审核', 'read'),
('NOTIF20240306001', 13, 'warning', '缺勤预警', '您已连续3天未打卡,请及时处理', 'read'),
('NOTIF20240310001', 12, 'warning', '日志逾期提醒', '您有日志提交逾期,请尽快补交', 'unread'),
('NOTIF20240315001', 6, 'system', '系统维护通知', '系统将于本周六进行维护,届时将暂停服务2小时', 'unread');

-- =============================================
-- 测试数据导入完成
-- =============================================
SELECT '测试数据导入完成!' AS message;
SELECT '教师用户数量:' AS label, COUNT(*) AS count FROM user WHERE role = 'teacher'
UNION ALL
SELECT '学生用户数量:', COUNT(*) FROM user WHERE role = 'student'
UNION ALL
SELECT '实习申报数量:', COUNT(*) FROM internship_application
UNION ALL
SELECT '打卡记录数量:', COUNT(*) FROM checkin
UNION ALL
SELECT '实习日志数量:', COUNT(*) FROM diary
UNION ALL
SELECT '成果记录数量:', COUNT(*) FROM achievement
UNION ALL
SELECT '通知数量:', COUNT(*) FROM notification;
