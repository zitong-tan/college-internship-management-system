# 数据库初始化指南

## 概述

本文档提供高校实习管理系统数据库的完整初始化指南,包括数据库创建、表结构设计和初始数据导入。

## 前置要求

- MySQL 8.0 或更高版本
- 具有CREATE DATABASE权限的MySQL用户
- MySQL客户端工具(命令行、MySQL Workbench或其他)

## 数据库设计

### 数据库信息

- **数据库名称**: `college_internship_system`
- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`
- **存储引擎**: InnoDB

### 表结构概览

系统包含15张核心表,分为以下几类:

#### 1. 用户与权限管理 (3张表)
- `user` - 用户基本信息表
- `teacher_permission` - 教师权限配置表
- `operation_log` - 操作日志表

#### 2. 基础数据字典 (2张表)
- `college` - 学院信息表
- `major` - 专业信息表

#### 3. 实习申报与审核 (3张表)
- `internship_application` - 实习申报主表
- `application_document` - 申报附件文档表
- `review_history` - 审核历史记录表

#### 4. 实习过程管理 (3张表)
- `checkin` - 打卡记录表
- `diary` - 实习日志表
- `warning` - 异常预警表

#### 5. 实习成果管理 (2张表)
- `achievement` - 实习成果主表
- `achievement_document` - 成果附件文档表

#### 6. 系统功能 (2张表)
- `notification` - 系统通知表
- `system_config` - 系统配置表

## 初始化步骤

### 步骤1: 创建数据库和表结构

使用以下任一方法执行 `schema.sql`:

**方法A: MySQL命令行**
```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

**方法B: MySQL交互式**
```bash
mysql -u root -p
source /path/to/src/main/resources/sql/schema.sql
```

**方法C: MySQL Workbench**
1. 打开MySQL Workbench并连接到服务器
2. 打开 `schema.sql` 文件
3. 点击执行按钮

### 步骤2: 插入初始数据

执行 `data.sql` 插入基础数据:

```bash
mysql -u root -p < src/main/resources/sql/data.sql
```

### 步骤3: 验证数据库

执行验证脚本检查初始化结果:

```bash
mysql -u root -p < src/main/resources/sql/verify.sql
```

预期结果:
- 15张表全部创建成功
- 8个学院数据
- 20个专业数据
- 13个用户数据(1个管理员 + 4个教师 + 8个学生)
- 4条教师权限配置
- 10条系统配置

## 初始数据说明

### 测试用户账号

所有用户的默认密码: **123456** (BCrypt加密存储)

#### 管理员账号
| 用户名 | 姓名 | 角色 | 工号 |
|--------|------|------|------|
| admin | 系统管理员 | admin | T000001 |

#### 教师账号
| 用户名 | 姓名 | 学院 | 工号 |
|--------|------|------|------|
| teacher_cs01 | 张教授 | 计算机科学与技术学院 | T100001 |
| teacher_cs02 | 李老师 | 计算机科学与技术学院 | T100002 |
| teacher_ee01 | 王教授 | 电子工程学院 | T200001 |
| teacher_ba01 | 赵老师 | 商学院 | T300001 |

#### 学生账号
| 用户名 | 姓名 | 学院 | 专业 | 学号 |
|--------|------|------|------|------|
| student001 | 陈小明 | 计算机科学与技术学院 | 计算机科学与技术 | 2021001001 |
| student002 | 刘小红 | 计算机科学与技术学院 | 计算机科学与技术 | 2021001002 |
| student003 | 杨小强 | 计算机科学与技术学院 | 软件工程 | 2021001003 |
| student004 | 周小丽 | 电子工程学院 | 电子信息工程 | 2021002001 |
| student005 | 吴小军 | 商学院 | 工商管理 | 2021003001 |
| student006 | 郑小芳 | 计算机科学与技术学院 | 计算机科学与技术 | 2022001001 |
| student007 | 孙小伟 | 人工智能学院 | 人工智能 | 2022001002 |
| student008 | 马小玲 | 数据科学学院 | 数据科学与大数据技术 | 2022002001 |

### 学院数据

- 计算机科学与技术学院 (CS)
- 电子工程学院 (EE)
- 机械工程学院 (ME)
- 商学院 (BA)
- 文学院 (LA)
- 软件学院 (SE)
- 人工智能学院 (AI)
- 数据科学学院 (DS)

### 系统配置

| 配置项 | 值 | 说明 |
|--------|-----|------|
| checkin.required_days | 5天/周 | 每周要求打卡天数 |
| diary.daily_required | true | 是否要求每日日志 |
| file.max_size | 10MB | 文件上传最大大小 |
| warning.absent_threshold | 3天 | 缺勤预警阈值 |
| achievement.pass_score | 60分 | 成果及格分数 |

## 配置应用程序

更新 `application.yml` 中的数据库连接信息:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/college_internship_system?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

## 常见问题

### Q1: 执行schema.sql时报错"数据库已存在"
**A**: 脚本使用 `CREATE DATABASE IF NOT EXISTS`,不会报错。如需重新创建,可先手动删除数据库。

### Q2: 中文数据显示乱码
**A**: 确保MySQL服务器和客户端都使用utf8mb4字符集。检查my.cnf配置:
```ini
[mysqld]
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
```

### Q3: 如何重置数据库
**A**: 执行以下命令:
```sql
DROP DATABASE IF EXISTS college_internship_system;
```
然后重新执行schema.sql和data.sql。

### Q4: 如何修改测试用户密码
**A**: 测试密码已使用BCrypt加密。如需修改,使用BCrypt工具生成新密码哈希值,然后更新user表。

## 安全建议

1. **生产环境**: 删除所有测试用户,创建真实用户
2. **密码策略**: 强制用户首次登录后修改密码
3. **权限控制**: 为应用程序创建专用MySQL用户,仅授予必要权限
4. **备份策略**: 定期备份数据库,建议每日增量备份

## 下一步

数据库初始化完成后,可以:
1. 启动Spring Boot应用程序
2. 访问API文档: http://localhost:8080/api/v1/doc.html
3. 使用测试账号登录系统
4. 开始开发和测试功能模块

## 参考文档

- [MySQL 8.0 官方文档](https://dev.mysql.com/doc/refman/8.0/en/)
- [MyBatis Plus 文档](https://baomidou.com/)
- 项目需求文档: `.kiro/specs/college-internship-backend/requirements.md`
- 项目设计文档: `.kiro/specs/college-internship-backend/design.md`
