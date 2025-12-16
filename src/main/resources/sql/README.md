# 数据库初始化说明

## 文件说明

- `schema.sql`: 数据库表结构创建脚本,包含15张核心表
- `data.sql`: 初始数据插入脚本,包含学院、专业、测试用户等基础数据

## 使用方法

### 方法1: 使用MySQL命令行

```bash
# 1. 登录MySQL
mysql -u root -p

# 2. 执行schema.sql创建数据库和表
source /path/to/schema.sql

# 3. 执行data.sql插入初始数据
source /path/to/data.sql
```

### 方法2: 使用MySQL Workbench

1. 打开MySQL Workbench
2. 连接到MySQL服务器
3. 打开 `schema.sql` 文件并执行
4. 打开 `data.sql` 文件并执行

### 方法3: 使用命令行直接执行

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
mysql -u root -p < src/main/resources/sql/data.sql
```

## 数据库信息

- **数据库名**: `college_internship_system`
- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`

## 表结构说明

系统包含15张核心表:

1. `user` - 用户表
2. `college` - 学院表
3. `major` - 专业表
4. `internship_application` - 实习申报表
5. `application_document` - 申报文档表
6. `review_history` - 审核历史表
7. `checkin` - 打卡记录表
8. `diary` - 实习日志表
9. `warning` - 异常预警表
10. `achievement` - 实习成果表
11. `achievement_document` - 成果文档表
12. `notification` - 通知表
13. `teacher_permission` - 教师权限表
14. `system_config` - 系统配置表
15. `operation_log` - 操作日志表

## 测试数据说明

### 测试用户

所有测试用户的默认密码均为: `123456`

**管理员账号:**
- 用户名: `admin`
- 角色: 管理员

**教师账号:**
- `teacher_cs01` - 张教授 (计算机学院)
- `teacher_cs02` - 李老师 (计算机学院)
- `teacher_ee01` - 王教授 (电子工程学院)
- `teacher_ba01` - 赵老师 (商学院)

**学生账号:**
- `student001` - 陈小明 (计算机科学与技术)
- `student002` - 刘小红 (计算机科学与技术)
- `student003` - 杨小强 (软件工程)
- `student004` - 周小丽 (电子信息工程)
- `student005` - 吴小军 (工商管理)
- `student006` - 郑小芳 (计算机科学与技术)
- `student007` - 孙小伟 (人工智能)
- `student008` - 马小玲 (数据科学与大数据技术)

### 基础数据

- **8个学院**: 计算机、电子工程、机械工程、商学院、文学院、软件学院、人工智能学院、数据科学学院
- **20个专业**: 覆盖各学院的主要专业
- **系统配置**: 打卡要求、文件上传限制、预警阈值等

## 注意事项

1. 执行脚本前请确保MySQL服务已启动
2. 建议使用root用户或具有CREATE DATABASE权限的用户执行
3. 如果数据库已存在,脚本会先删除再重新创建
4. 密码使用BCrypt加密,加密强度为10
5. 所有时间字段使用DATETIME类型,默认值为CURRENT_TIMESTAMP
