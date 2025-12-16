# Requirements Document

## Introduction

本项目旨在开发一个高校实习全流程管理与成果归档平台的后端系统。该系统聚焦高校与学生两端,通过"学生自主填报 + 学校集中审核与管控"的模式,实现实习流程的数字化、标准化与可追溯。系统采用 Spring Boot 框架开发,使用 MySQL 数据库存储结构化数据,使用阿里云 OSS 存储文件,严格按照接口文档规范实现所有 API 接口。

## Glossary

- **System**: 高校实习管理系统(College Internship Management System)
- **Student**: 在校实习学生用户
- **Teacher**: 高校指导教师用户
- **Admin**: 高校管理员用户
- **Application**: 实习申报记录
- **Diary**: 实习日志(包括日报、周报、月报)
- **Achievement**: 实习成果
- **Checkin**: 实习打卡记录
- **JWT**: JSON Web Token,用于用户身份认证
- **OSS**: 阿里云对象存储服务
- **API**: Application Programming Interface,应用程序接口

## Requirements

### Requirement 1: 用户认证与授权

**User Story:** 作为系统用户(学生/教师/管理员),我希望能够安全地登录系统并访问相应权限的功能,以便进行实习管理相关操作

#### Acceptance Criteria

1. WHEN a user submits valid credentials with role information THEN the System SHALL generate JWT token and return user information
2. WHEN a user submits invalid credentials THEN the System SHALL reject the login and return error code 1001
3. WHEN an authenticated user accesses protected resources THEN the System SHALL validate the JWT token
4. WHEN a JWT token expires THEN the System SHALL return error code 1002
5. WHEN a user logs out THEN the System SHALL invalidate the current session

### Requirement 2: 实习申报管理

**User Story:** 作为学生,我希望能够创建、修改和查看实习申报,以便向学校报备我的实习信息

#### Acceptance Criteria

1. WHEN a Student creates an internship application with complete information THEN the System SHALL save the application and set status to pending_teacher_review
2. WHEN a Student queries application list THEN the System SHALL return only applications belonging to that Student
3. WHEN a Student modifies an application in draft or rejected status THEN the System SHALL update the application information
4. WHEN a Student attempts to modify an approved application THEN the System SHALL reject the modification and return error code 2003
5. WHEN a Student cancels an application THEN the System SHALL update the status to cancelled

### Requirement 3: 审核流程管理

**User Story:** 作为教师,我希望能够审核学生的实习申报,以便确保实习信息的真实性和完整性

#### Acceptance Criteria

1. WHEN a Teacher queries pending applications THEN the System SHALL return applications with status pending_teacher_review
2. WHEN a Teacher approves an application THEN the System SHALL update status to pending_admin_review and record review history
3. WHEN a Teacher rejects an application THEN the System SHALL update status to teacher_rejected and save rejection comment
