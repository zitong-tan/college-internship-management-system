# Design Document

## Overview

本系统采用 Spring Boot 3.x + MyBatis Plus + MySQL + Redis + 阿里云OSS 的技术架构,实现高校实习管理平台的后端服务。系统严格遵循 RESTful API 设计规范,所有接口返回统一的 JSON 格式响应。采用 JWT 进行身份认证,基于角色的访问控制(RBAC)实现权限管理。

### 技术栈

- **框架**: Spring Boot 3.2.x
- **ORM**: MyBatis Plus 3.5.x
- **数据库**: MySQL 8.0+
- **缓存**: Redis 7.x
- **文件存储**: 阿里云 OSS
- **认证**: JWT (jjwt 0.12.x)
- **API文档**: Knife4j (Swagger)
- **工具库**: Hutool, Lombok, MapStruct

## Architecture

### 分层架构

```
┌─────────────────────────────────────┐
│         Controller Layer            │  API接口层,处理HTTP请求
├─────────────────────────────────────┤
│          Service Layer              │  业务逻辑层,实现核心功能
├─────────────────────────────────────┤
│          Mapper Layer               │  数据访问层,操作数据库
├─────────────────────────────────────┤
│         Database (MySQL)            │  数据持久化
└─────────────────────────────────────┘

         ┌──────────────┐
         │  Redis Cache │  缓存层
         └──────────────┘
         
         ┌──────────────┐
         │  Aliyun OSS  │  文件存储
         └──────────────┘
```

### 包结构设计

```
com.software.collegeinternshipmanagementsystem
├── config              # 配置类
│   ├── SecurityConfig
│   ├── OssConfig
│   ├── RedisConfig
│   └── MybatisPlusConfig
├── controller          # 控制器
│   ├── auth
│   ├── internship
│   ├── review
│   ├── process
│   ├── achievement
│   ├── statistics
│   ├── system
│   ├── file
│   └── dictionary
├── service             # 服务层
│   ├── impl
│   └── interfaces
├── mapper              # 数据访问层
├── entity              # 实体类
├── dto                 # 数据传输对象
│   ├── request
│   └── response
├── vo                  # 视图对象
├── enums               # 枚举类
├── exception           # 异常处理
├── interceptor         # 拦截器
├── filter              # 过滤器
├── util                # 工具类
├── common              # 公共类
│   ├── Result          # 统一响应
│   └── PageResult      # 分页响应
└── aspect              # 切面
```

## Components and Interfaces

### 1. 认证与授权模块

**核心组件:**
- `AuthController`: 处理登录、登出请求
- `JwtTokenProvider`: JWT token 生成和验证
- `JwtAuthenticationFilter`: JWT 认证过滤器
- `UserDetailsServiceImpl`: 加载用户信息

**关键接口:**
- `POST /api/v1/auth/login`: 用户登录
- `POST /api/v1/auth/logout`: 用户登出
- `GET /api/v1/user/profile`: 获取用户信息
- `PUT /api/v1/user/profile`: 更新用户信息
- `PUT /api/v1/user/password`: 修改密码

### 2. 实习申报模块

**核心组件:**
- `InternshipApplicationController`: 申报接口控制器
- `InternshipApplicationService`: 申报业务逻辑
- `ApplicationMapper`: 申报数据访问

**关键接口:**
- `POST /api/v1/internship/application`: 创建申报
- `GET /api/v1/internship/application/{id}`: 获取申报详情
- `GET /api/v1/internship/application/list`: 获取申报列表
- `PUT /api/v1/internship/application/{id}`: 修改申报
- `DELETE /api/v1/internship/application/{id}`: 撤销申报

### 3. 审核管理模块

**核心组件:**
- `ReviewController`: 审核接口控制器
- `ReviewService`: 审核业务逻辑
- `ReviewHistoryMapper`: 审核历史数据访问

**关键接口:**
- `GET /api/v1/review/applications`: 获取待审核列表
- `POST /api/v1/review/application/{id}/teacher-review`: 教师审核
- `POST /api/v1/review/application/{id}/admin-review`: 管理员审核
- `POST /api/v1/review/applications/batch`: 批量审核

### 4. 过程管理模块

**核心组件:**
- `ProcessController`: 过程管理控制器
- `CheckinService`: 打卡服务
- `DiaryService`: 日志服务
- `WarningService`: 预警服务

**关键接口:**
- `POST /api/v1/process/checkin`: 提交打卡
- `GET /api/v1/process/checkin/list`: 获取打卡列表
- `POST /api/v1/process/diary`: 提交日志
- `GET /api/v1/process/diary/list`: 获取日志列表
- `POST /api/v1/process/diary/{id}/review`: 批阅日志
- `GET /api/v1/process/warnings`: 获取预警列表

### 5. 成果管理模块

**核心组件:**
- `AchievementController`: 成果管理控制器
- `AchievementService`: 成果业务逻辑
- `AchievementMapper`: 成果数据访问

**关键接口:**
- `POST /api/v1/achievement/submit`: 提交成果
- `GET /api/v1/achievement/{id}`: 获取成果详情
- `GET /api/v1/achievement/list`: 获取成果列表
- `POST /api/v1/achievement/{id}/evaluate`: 评价成果
- `POST /api/v1/achievement/{id}/excellence`: 加入优秀成果库

### 6. 统计分析模块

**核心组件:**
- `StatisticsController`: 统计分析控制器
- `StatisticsService`: 统计业务逻辑
- `StatisticsMapper`: 统计数据访问

**关键接口:**
- `GET /api/v1/statistics/dashboard`: 获取数据看板
- `GET /api/v1/statistics/by-college`: 按学院统计
- `GET /api/v1/statistics/by-major`: 按专业统计
- `GET /api/v1/statistics/trend`: 获取趋势数据
- `POST /api/v1/statistics/export`: 导出报表

### 7. 文件上传模块

**核心组件:**
- `FileController`: 文件上传控制器
- `OssService`: OSS 文件服务
- `OssUtil`: OSS 工具类

**关键接口:**
- `GET /api/v1/file/upload-token`: 获取上传凭证
- `POST /api/v1/file/upload`: 上传文件

## Data Models

### 核心实体设计

#### 1. User (用户表)
```sql
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(加密)',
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
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_username (username),
  INDEX idx_student_id (student_id),
  INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

#### 2. InternshipApplication (实习申报表)
```sql
CREATE TABLE `internship_application` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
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
  `status` VARCHAR(50) NOT NULL COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  INDEX idx_student_id (student_id),
  INDEX idx_status (status),
  INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习申报表';
```

#### 3. ApplicationDocument (申报文档表)
```sql
CREATE TABLE `application_document` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `type` VARCHAR(50) NOT NULL COMMENT '文档类型',
  `type_name` VARCHAR(50) COMMENT '类型名称',
  `name` VARCHAR(200) NOT NULL COMMENT '文件名',
  `url` VARCHAR(500) NOT NULL COMMENT '文件URL',
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申报文档表';
```

#### 4. ReviewHistory (审核历史表)
```sql
CREATE TABLE `review_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `reviewer_id` BIGINT NOT NULL COMMENT '审核人ID',
  `reviewer_name` VARCHAR(50) COMMENT '审核人姓名',
  `role` VARCHAR(20) COMMENT '审核人角色',
  `action` VARCHAR(50) NOT NULL COMMENT '操作',
  `comment` TEXT COMMENT '审核意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核历史表';
```

#### 5. Checkin (打卡记录表)
```sql
CREATE TABLE `checkin` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `checkin_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '打卡ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `checkin_time` DATETIME NOT NULL COMMENT '打卡时间',
  `latitude` DECIMAL(10,7) COMMENT '纬度',
  `longitude` DECIMAL(10,7) COMMENT '经度',
  `address` VARCHAR(500) COMMENT '地址',
  `photos` TEXT COMMENT '照片URLs(JSON)',
  `status` VARCHAR(20) DEFAULT 'normal' COMMENT '状态',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_application_id (application_id),
  INDEX idx_student_id (student_id),
  INDEX idx_checkin_time (checkin_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';
```

#### 6. Diary (实习日志表)
```sql
CREATE TABLE `diary` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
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
  `attachments` TEXT COMMENT '附件(JSON)',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态',
  `teacher_comment` TEXT COMMENT '教师评语',
  `score` INT COMMENT '评分',
  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `review_time` DATETIME COMMENT '批阅时间',
  INDEX idx_application_id (application_id),
  INDEX idx_student_id (student_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习日志表';
```

#### 7. Warning (异常预警表)
```sql
CREATE TABLE `warning` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `warning_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '预警ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `type` VARCHAR(20) NOT NULL COMMENT '类型: absent/overdue',
  `description` VARCHAR(500) COMMENT '描述',
  `level` VARCHAR(20) COMMENT '级别: low/medium/high',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_comment` TEXT COMMENT '处理意见',
  `handle_time` DATETIME COMMENT '处理时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_student_id (student_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常预警表';
```

#### 8. Achievement (实习成果表)
```sql
CREATE TABLE `achievement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `achievement_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '成果ID',
  `application_id` BIGINT NOT NULL COMMENT '申报ID',
  `student_id` BIGINT NOT NULL COMMENT '学生ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `summary` TEXT COMMENT '摘要',
  `self_attendance` INT COMMENT '自评-出勤',
  `self_ability` INT COMMENT '自评-能力',
  `self_attitude` INT COMMENT '自评-态度',
  `self_overall` INT COMMENT '自评-综合',
  `self_comment` TEXT COMMENT '自评意见',
  `process_score` INT COMMENT '过程表现分',
  `achievement_score` INT COMMENT '成果质量分',
  `final_score` INT COMMENT '最终成绩',
  `level` VARCHAR(20) COMMENT '等级',
  `teacher_comment` TEXT COMMENT '教师评语',
  `status` VARCHAR(20) DEFAULT 'submitted' COMMENT '状态',
  `is_excellent` TINYINT DEFAULT 0 COMMENT '是否优秀',
  `excellence_reason` TEXT COMMENT '优秀理由',
  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `evaluate_time` DATETIME COMMENT '评价时间',
  INDEX idx_student_id (student_id),
  INDEX idx_status (status),
  INDEX idx_is_excellent (is_excellent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习成果表';
```

#### 9. AchievementDocument (成果文档表)
```sql
CREATE TABLE `achievement_document` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `achievement_id` BIGINT NOT NULL COMMENT '成果ID',
  `type` VARCHAR(50) NOT NULL COMMENT '文档类型',
  `type_name` VARCHAR(50) COMMENT '类型名称',
  `name` VARCHAR(200) NOT NULL COMMENT '文件名',
  `url` VARCHAR(500) NOT NULL COMMENT '文件URL',
  `size` BIGINT COMMENT '文件大小',
  `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_achievement_id (achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成果文档表';
```

#### 10. Notification (通知表)
```sql
CREATE TABLE `notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `notification_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` VARCHAR(50) NOT NULL COMMENT '类型',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `status` VARCHAR(20) DEFAULT 'unread' COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';
```

#### 11. College (学院表)
```sql
CREATE TABLE `college` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `college_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '学院ID',
  `college_name` VARCHAR(100) NOT NULL COMMENT '学院名称',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';
```

#### 12. Major (专业表)
```sql
CREATE TABLE `major` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `major_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '专业ID',
  `major_name` VARCHAR(100) NOT NULL COMMENT '专业名称',
  `college_id` VARCHAR(50) NOT NULL COMMENT '学院ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';
```

#### 13. TeacherPermission (教师权限表)
```sql
CREATE TABLE `teacher_permission` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
  `managed_colleges` TEXT COMMENT '管理学院(JSON)',
  `managed_majors` TEXT COMMENT '管理专业(JSON)',
  `permissions` TEXT COMMENT '权限列表(JSON)',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师权限表';
```

#### 14. SystemConfig (系统配置表)
```sql
CREATE TABLE `system_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `config_key` VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值(JSON)',
  `description` VARCHAR(500) COMMENT '描述',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
```

#### 15. OperationLog (操作日志表)
```sql
CREATE TABLE `operation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '用户ID',
  `username` VARCHAR(50) COMMENT '用户名',
  `operation` VARCHAR(100) COMMENT '操作',
  `method` VARCHAR(200) COMMENT '方法名',
  `params` TEXT COMMENT '参数',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: JWT Token Validation Consistency
*For any* valid JWT token, decoding and validating the token should return the same user information that was encoded
**Validates: Requirements 1.1, 1.3**

### Property 2: Application Status Transition Validity
*For any* internship application, status transitions should follow the defined workflow (draft → pending_teacher_review → pending_admin_review → approved)
**Validates: Requirements 2.1, 3.2, 3.4**

### Property 3: Role-Based Access Control
*For any* API endpoint with role restrictions, users without the required role should receive a 403 error
**Validates: Requirements 1.4, 8.4**

### Property 4: Pagination Consistency
*For any* paginated query, the sum of items across all pages should equal the total count
**Validates: Requirements 2.3, 3.1, 4.3, 4.4, 6.4**

### Property 5: File Upload URL Validity
*For any* successfully uploaded file, the returned URL should be accessible and point to the correct file
**Validates: Requirements 9.2**

### Property 6: Password Encryption Irreversibility
*For any* user password, the encrypted password should not be reversible to the original password
**Validates: Requirements 12.1**

### Property 7: Notification Creation on Status Change
*For any* application status change, a notification should be created for the relevant user
**Validates: Requirements 10.5**

### Property 8: Statistics Aggregation Accuracy
*For any* statistical query, the aggregated numbers should match the sum of individual records
**Validates: Requirements 7.1, 7.2, 7.3**

### Property 9: Review History Completeness
*For any* application, all status changes should have corresponding review history records
**Validates: Requirements 3.2, 3.3**

### Property 10: API Response Format Consistency
*For any* API response, it should contain code, message, data, and timestamp fields
**Validates: Requirements 13.1-13.5**

## Error Handling

### 异常处理策略

1. **全局异常处理器**: 使用 `@ControllerAdvice` 统一处理所有异常
2. **自定义业务异常**: 定义 `BusinessException` 携带错误码和消息
3. **参数校验异常**: 使用 `@Valid` 和 `BindingResult` 处理参数验证
4. **数据库异常**: 捕获 SQL 异常并转换为友好提示
5. **文件上传异常**: 处理文件大小、格式等限制异常

### 错误码设计

```java
public enum ErrorCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    
    // 业务错误码
    INVALID_CREDENTIALS(1001, "用户名或密码错误"),
    TOKEN_EXPIRED(1002, "Token已失效"),
    NO_PERMISSION(1003, "无访问权限"),
    APPLICATION_INCOMPLETE(2001, "申报信息不完整"),
    APPLICATION_EXISTS(2002, "申报已存在"),
    STATUS_NOT_MODIFIABLE(2003, "状态不允许修改"),
    FILE_UPLOAD_FAILED(3001, "文件上传失败"),
    FILE_FORMAT_UNSUPPORTED(3002, "文件格式不支持"),
    FILE_SIZE_EXCEEDED(3003, "文件大小超限"),
    DATA_NOT_FOUND(4001, "数据不存在"),
    DATA_DELETED(4002, "数据已被删除"),
    SYSTEM_BUSY(5001, "系统繁忙，请稍后重试");
}
```

## Testing Strategy

### 单元测试

- 使用 JUnit 5 + Mockito 进行单元测试
- 测试覆盖率目标: 核心业务逻辑 > 80%
- 重点测试: Service 层业务逻辑、工具类方法

### 集成测试

- 使用 Spring Boot Test 进行集成测试
- 测试数据库操作、API 接口
- 使用 H2 内存数据库或 Testcontainers

### API 测试

- 使用 Postman/Apifox 进行 API 测试
- 编写测试用例覆盖所有接口
- 测试正常流程和异常情况

### 性能测试

- 使用 JMeter 进行压力测试
- 测试并发场景: 300 学生同时提交、100 教师同时审核
- 监控响应时间、吞吐量、错误率

## Security Considerations

### 认证安全

- JWT token 有效期设置为 24 小时
- Refresh token 有效期设置为 7 天
- Token 存储在 Redis 中,支持主动失效

### 密码安全

- 使用 BCrypt 加密密码,强度因子 10
- 密码长度要求 6-20 位
- 支持密码复杂度验证

### 接口安全

- 所有接口(除登录外)需要 JWT 认证
- 基于角色的访问控制(RBAC)
- 防止 SQL 注入: 使用 MyBatis 参数化查询
- 防止 XSS 攻击: 对用户输入进行转义

### 数据安全

- 敏感信息加密存储
- 操作日志记录关键操作
- 定期数据备份

## Performance Optimization

### 数据库优化

- 合理设计索引,提高查询效率
- 使用分页查询,避免一次性加载大量数据
- 使用连接池管理数据库连接

### 缓存策略

- 使用 Redis 缓存热点数据
- 缓存用户信息、字典数据
- 设置合理的过期时间

### 文件存储优化

- 使用阿里云 OSS 存储文件
- 支持直传,减轻服务器压力
- 设置 CDN 加速访问

### 接口优化

- 异步处理耗时操作
- 批量操作减少数据库交互
- 合理使用事务,避免长事务
