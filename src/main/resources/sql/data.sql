-- =============================================
-- 高校实习管理系统初始数据脚本
-- =============================================

USE `college_internship_system`;

-- =============================================
-- 1. 插入学院数据
-- =============================================
INSERT INTO `college` (`college_id`, `college_name`) VALUES
('CS', '计算机科学与技术学院'),
('EE', '电子工程学院'),
('ME', '机械工程学院'),
('BA', '商学院'),
('LA', '文学院'),
('SE', '软件学院'),
('AI', '人工智能学院'),
('DS', '数据科学学院');

-- =============================================
-- 2. 插入专业数据
-- =============================================
INSERT INTO `major` (`major_id`, `major_name`, `college_id`) VALUES
-- 计算机科学与技术学院
('CS01', '计算机科学与技术', 'CS'),
('CS02', '网络工程', 'CS'),
('CS03', '信息安全', 'CS'),
-- 电子工程学院
('EE01', '电子信息工程', 'EE'),
('EE02', '通信工程', 'EE'),
('EE03', '自动化', 'EE'),
-- 机械工程学院
('ME01', '机械设计制造及其自动化', 'ME'),
('ME02', '工业设计', 'ME'),
-- 商学院
('BA01', '工商管理', 'BA'),
('BA02', '市场营销', 'BA'),
('BA03', '会计学', 'BA'),
('BA04', '金融学', 'BA'),
-- 文学院
('LA01', '汉语言文学', 'LA'),
('LA02', '新闻学', 'LA'),
-- 软件学院
('SE01', '软件工程', 'SE'),
('SE02', '数字媒体技术', 'SE'),
-- 人工智能学院
('AI01', '人工智能', 'AI'),
('AI02', '智能科学与技术', 'AI'),
-- 数据科学学院
('DS01', '数据科学与大数据技术', 'DS'),
('DS02', '统计学', 'DS');

-- =============================================
-- 3. 插入测试用户数据
-- 注意: 密码使用明文存储, 原始密码均为 "123456"
-- =============================================

-- 管理员用户
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `teacher_id`, `email`, `phone`, `status`) VALUES
('admin', '123456', '系统管理员', 'admin', 'T000001', 'admin@university.edu.cn', '13800000000', 'active');

-- 教师用户
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `teacher_id`, `college`, `email`, `phone`, `status`) VALUES
('teacher_cs01', '123456', '张教授', 'teacher', 'T100001', '计算机科学与技术学院', 'zhang@university.edu.cn', '13800000001', 'active'),
('teacher_cs02', '123456', '李老师', 'teacher', 'T100002', '计算机科学与技术学院', 'li@university.edu.cn', '13800000002', 'active'),
('teacher_ee01', '123456', '王教授', 'teacher', 'T200001', '电子工程学院', 'wang@university.edu.cn', '13800000003', 'active'),
('teacher_ba01', '123456', '赵老师', 'teacher', 'T300001', '商学院', 'zhao@university.edu.cn', '13800000004', 'active');

-- 学生用户
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `student_id`, `college`, `major`, `grade`, `class_name`, `email`, `phone`, `status`) VALUES
('student001', '123456', '陈小明', 'student', '2021001001', '计算机科学与技术学院', '计算机科学与技术', '2021', '计科2101', 'chen@student.edu.cn', '13900000001', 'active'),
('student002', '123456', '刘小红', 'student', '2021001002', '计算机科学与技术学院', '计算机科学与技术', '2021', '计科2101', 'liu@student.edu.cn', '13900000002', 'active'),
('student003', '123456', '杨小强', 'student', '2021001003', '计算机科学与技术学院', '软件工程', '2021', '软工2101', 'yang@student.edu.cn', '13900000003', 'active'),
('student004', '123456', '周小丽', 'student', '2021002001', '电子工程学院', '电子信息工程', '2021', '电信2101', 'zhou@student.edu.cn', '13900000004', 'active'),
('student005', '123456', '吴小军', 'student', '2021003001', '商学院', '工商管理', '2021', '工商2101', 'wu@student.edu.cn', '13900000005', 'active'),
('student006', '123456', '郑小芳', 'student', '2022001001', '计算机科学与技术学院', '计算机科学与技术', '2022', '计科2201', 'zheng@student.edu.cn', '13900000006', 'active'),
('student007', '123456', '孙小伟', 'student', '2022001002', '人工智能学院', '人工智能', '2022', 'AI2201', 'sun@student.edu.cn', '13900000007', 'active'),
('student008', '123456', '马小玲', 'student', '2022002001', '数据科学学院', '数据科学与大数据技术', '2022', '数科2201', 'ma@student.edu.cn', '13900000008', 'active');

-- =============================================
-- 4. 插入教师权限数据
-- =============================================
INSERT INTO `teacher_permission` (`teacher_id`, `managed_colleges`, `managed_majors`, `permissions`) VALUES
(2, '["计算机科学与技术学院"]', '["计算机科学与技术", "网络工程", "信息安全"]', '["review_application", "review_diary", "evaluate_achievement"]'),
(3, '["计算机科学与技术学院"]', '["计算机科学与技术"]', '["review_application", "review_diary"]'),
(4, '["电子工程学院"]', '["电子信息工程", "通信工程", "自动化"]', '["review_application", "review_diary", "evaluate_achievement"]'),
(5, '["商学院"]', '["工商管理", "市场营销", "会计学", "金融学"]', '["review_application", "review_diary", "evaluate_achievement"]');

-- =============================================
-- 5. 插入系统配置数据
-- =============================================
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('checkin.required_days', '{"value": 5, "unit": "days"}', '每周要求打卡天数'),
('diary.daily_required', '{"value": true}', '是否要求每日日志'),
('diary.weekly_required', '{"value": true}', '是否要求每周周报'),
('diary.monthly_required', '{"value": true}', '是否要求每月月报'),
('file.max_size', '{"value": 10485760, "unit": "bytes"}', '文件上传最大大小(10MB)'),
('file.allowed_types', '{"types": ["pdf", "doc", "docx", "jpg", "jpeg", "png"]}', '允许上传的文件类型'),
('warning.absent_threshold', '{"value": 3, "unit": "days"}', '缺勤预警阈值'),
('warning.overdue_threshold', '{"value": 2, "unit": "days"}', '逾期预警阈值'),
('achievement.pass_score', '{"value": 60}', '成果及格分数'),
('achievement.excellent_score', '{"value": 90}', '优秀成果分数线');