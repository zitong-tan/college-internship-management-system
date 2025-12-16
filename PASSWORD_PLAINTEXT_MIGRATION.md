# 密码明文存储迁移说明

## 修改概述

系统已从 BCrypt 加密存储密码改为明文存储密码。

## 修改内容

### 1. Java 代码修改

#### 1.1 AuthServiceImpl.java
- 移除了 `BCryptPasswordEncoder` 依赖
- 登录验证从 `passwordEncoder.matches()` 改为直接字符串比对 `equals()`

#### 1.2 UserServiceImpl.java
- 移除了 `BCryptPasswordEncoder` 依赖注入
- 创建用户时，密码直接存储，不再加密
- 修改密码时，直接存储新密码，不再加密
- 批量导入用户时，密码直接存储，不再加密

#### 1.3 SecurityConfig.java
- 移除了 `BCryptPasswordEncoder` Bean 配置
- 添加了注释说明密码现在使用明文存储

#### 1.4 PasswordUtil.java
- `encode()` 方法现在直接返回原始密码
- `matches()` 方法改为简单的字符串比对

### 2. 数据库脚本修改

#### 2.1 src/main/resources/sql/data.sql
- 所有用户的密码从 BCrypt 加密值改为明文 `123456`
- 更新了注释说明

#### 2.2 deployment/test-data.sql
- 教师用户密码从 BCrypt 加密值改为明文 `teacher123`
- 学生用户密码从 BCrypt 加密值改为明文 `student123`
- 更新了注释说明

#### 2.3 deployment/insert-admin.sql
- 管理员密码从 BCrypt 加密值改为明文 `123456`
- 更新了注释说明

## 测试账号

### 管理员账号
- 用户名: `admin`
- 密码: `123456`

### 教师账号
- 用户名: `teacher_cs01`, `teacher_cs02`, `teacher_ee01`, `teacher_ba01`
- 密码: `123456` (data.sql) 或 `teacher123` (test-data.sql)

### 学生账号
- 用户名: `student001` ~ `student015`
- 密码: `123456` (data.sql) 或 `student123` (test-data.sql)

## 重要提示

⚠️ **安全警告**: 明文存储密码存在严重的安全风险，不建议在生产环境使用。此修改仅适用于：
- 开发环境
- 测试环境
- 学习演示环境

## 数据库迁移

如果数据库中已有使用 BCrypt 加密的密码数据，需要执行以下操作：

### 方案1：重新初始化数据库
```sql
-- 删除并重新创建数据库
DROP DATABASE IF EXISTS `college_internship_system`;
CREATE DATABASE `college_internship_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 重新执行初始化脚本
SOURCE src/main/resources/sql/schema.sql;
SOURCE src/main/resources/sql/data.sql;
```

### 方案2：更新现有密码
```sql
-- 将所有用户密码更新为明文
UPDATE `user` SET `password` = '123456' WHERE `role` = 'admin';
UPDATE `user` SET `password` = '123456' WHERE `role` = 'teacher';
UPDATE `user` SET `password` = '123456' WHERE `role` = 'student';
```

## 验证修改

1. 启动应用程序
2. 使用测试账号登录
3. 尝试修改密码功能
4. 尝试创建新用户功能

所有密码相关功能应该正常工作，但密码将以明文形式存储在数据库中。

## 回滚方案

如需恢复到 BCrypt 加密存储，请参考 Git 历史记录中的上一个版本。

---

**修改日期**: 2024-12-16
**修改人**: 系统管理员
