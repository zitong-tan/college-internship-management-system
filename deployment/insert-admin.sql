-- =============================================
-- 更新管理员账号密码
-- 用户名: admin
-- 新密码: 123456 (明文存储)
-- =============================================

USE `college_internship_system`;

-- 更新管理员密码（明文存储）
UPDATE `user` 
SET `password` = '123456',
    `update_time` = NOW()
WHERE `username` = 'admin' AND `role` = 'admin';

SELECT '管理员密码更新成功!' AS message;
SELECT '用户名: admin' AS info
UNION ALL
SELECT '密码: 123456 (明文存储)';
