# 项目演示指南 (Project Demonstration Guide)

## 一、项目概述

**项目名称**: 高校实习全流程管理与成果归档平台后端系统  
**技术栈**: Spring Boot 3.2 + MyBatis Plus + MySQL + Redis + 阿里云OSS  
**接口数量**: 50个RESTful API接口  
**数据库表**: 15张核心业务表

---

## 二、快速启动

### 1. 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 7.x
- Maven 3.6+
- 阿里云OSS账号(可选)

### 2. 数据库初始化
```bash
# 1. 创建数据库
mysql -u root -p < deployment/init-database.sql

# 2. 初始化表结构
mysql -u root -p internship_system < src/main/resources/sql/schema.sql

# 3. 导入基础数据
mysql -u root -p internship_system < src/main/resources/sql/data.sql

# 4. 导入测试数据(可选)
mysql -u root -p internship_system < deployment/test-data.sql
```

### 3. 配置文件修改
编辑 `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/internship_system
    username: your_username
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password

# OSS配置(如果使用文件上传功能)
aliyun:
  oss:
    endpoint: your-endpoint
    access-key-id: your-access-key
    access-key-secret: your-secret
    bucket-name: your-bucket
```

### 4. 启动应用
```bash
# 方式1: Maven启动
mvn spring-boot:run

# 方式2: 打包后启动
mvn clean package
java -jar target/college-internship-management-system-0.0.1-SNAPSHOT.jar

# 方式3: Docker启动
cd deployment
docker-compose up -d
```

### 5. 验证启动
访问: `http://localhost:8080/api/v1/dictionary/colleges`

预期响应:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "collegeId": "C001",
      "collegeName": "计算机学院"
    }
  ],
  "timestamp": 1702627200000
}
```

---

## 三、演示流程

### 场景1: 学生实习申报流程

#### Step 1: 学生登录
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "student001",
  "password": "123456",
  "role": "student"
}
```

**演示要点**:
- ✅ 返回JWT token
- ✅ 返回用户信息
- ✅ Token有效期24小时

#### Step 2: 创建实习申报
```http
POST /api/v1/internship/application
Authorization: Bearer {token}
Content-Type: application/json

{
  "companyName": "阿里巴巴集团",
  "industry": "互联网",
  "companyAddress": "浙江省杭州市余杭区文一西路969号",
  "contactPerson": "李经理",
  "contactPhone": "0571-12345678",
  "position": "Java开发实习生",
  "startDate": "2024-03-01",
  "endDate": "2024-06-30",
  "workContent": "参与后端系统开发",
  "documents": [
    {
      "type": "business_license",
      "name": "营业执照.pdf",
      "url": "https://example.com/license.pdf"
    }
  ]
}
```

**演示要点**:
- ✅ 申报创建成功
- ✅ 状态自动设置为"待教师审核"
- ✅ 返回申报ID

#### Step 3: 查看申报列表
```http
GET /api/v1/internship/application/list?page=1&pageSize=10
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 只返回当前学生的申报
- ✅ 支持分页
- ✅ 显示申报状态

---

### 场景2: 教师审核流程

#### Step 1: 教师登录
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "teacher001",
  "password": "123456",
  "role": "teacher"
}
```

#### Step 2: 获取待审核列表
```http
GET /api/v1/review/applications?status=pending_teacher_review&page=1&pageSize=10
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 返回待审核的申报列表
- ✅ 支持按学院、专业筛选
- ✅ 支持关键词搜索

#### Step 3: 审核申报
```http
POST /api/v1/review/application/{id}/teacher-review
Authorization: Bearer {token}
Content-Type: application/json

{
  "action": "approve",
  "comment": "材料完整，企业信息真实，同意通过"
}
```

**演示要点**:
- ✅ 审核通过后状态变为"待管理员审核"
- ✅ 记录审核历史
- ✅ 自动发送通知给学生

#### Step 4: 批量审核
```http
POST /api/v1/review/applications/batch
Authorization: Bearer {token}
Content-Type: application/json

{
  "applicationIds": ["APP001", "APP002", "APP003"],
  "action": "approve",
  "comment": "批量通过"
}
```

**演示要点**:
- ✅ 支持批量操作
- ✅ 返回成功和失败数量
- ✅ 提高审核效率

---

### 场景3: 实习过程管理

#### Step 1: 学生打卡
```http
POST /api/v1/process/checkin
Authorization: Bearer {token}
Content-Type: application/json

{
  "applicationId": "APP001",
  "checkinTime": "2024-03-01 09:00:00",
  "location": {
    "latitude": 30.2741,
    "longitude": 120.1551,
    "address": "浙江省杭州市余杭区文一西路969号"
  },
  "photos": ["https://example.com/photo.jpg"],
  "remark": "正常打卡"
}
```

**演示要点**:
- ✅ 记录打卡时间和位置
- ✅ 支持上传照片
- ✅ 返回打卡ID

#### Step 2: 提交实习日志
```http
POST /api/v1/process/diary
Authorization: Bearer {token}
Content-Type: application/json

{
  "applicationId": "APP001",
  "type": "daily",
  "date": "2024-03-01",
  "title": "第一天实习工作总结",
  "content": "今天主要了解了公司的项目架构...",
  "workContent": "学习项目文档，搭建开发环境",
  "gains": "了解了微服务架构的基本概念",
  "problems": "对Docker的使用还不够熟练"
}
```

**演示要点**:
- ✅ 支持日报、周报、月报
- ✅ 记录工作内容、收获、问题
- ✅ 等待教师批阅

#### Step 3: 教师批阅日志
```http
POST /api/v1/process/diary/{id}/review
Authorization: Bearer {token}
Content-Type: application/json

{
  "action": "approve",
  "comment": "记录详细，继续保持",
  "score": 95
}
```

**演示要点**:
- ✅ 教师可以评分和评语
- ✅ 学生可以查看批阅结果
- ✅ 记录批阅时间

#### Step 4: 查看异常预警
```http
GET /api/v1/process/warnings?type=absent&page=1&pageSize=10
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 自动检测缺勤和逾期
- ✅ 分级预警(低、中、高)
- ✅ 教师可以处理预警

---

### 场景4: 成果提交与评价

#### Step 1: 学生提交成果
```http
POST /api/v1/achievement/submit
Authorization: Bearer {token}
Content-Type: application/json

{
  "applicationId": "APP001",
  "title": "2024年春季实习总结报告",
  "summary": "在阿里巴巴实习期间，主要参与了...",
  "documents": [
    {
      "type": "report",
      "typeName": "实习报告",
      "name": "实习报告.pdf",
      "url": "https://example.com/report.pdf"
    }
  ],
  "selfEvaluation": {
    "attendance": 95,
    "ability": 90,
    "attitude": 95,
    "overall": 93,
    "comment": "通过本次实习，我学到了..."
  }
}
```

**演示要点**:
- ✅ 提交成果材料
- ✅ 学生自评
- ✅ 等待教师评价

#### Step 2: 教师评价成果
```http
POST /api/v1/achievement/{id}/evaluate
Authorization: Bearer {token}
Content-Type: application/json

{
  "processScore": 92,
  "achievementScore": 95,
  "finalScore": 94,
  "level": "excellent",
  "comment": "该生实习期间表现优秀，工作认真负责"
}
```

**演示要点**:
- ✅ 过程表现分和成果质量分
- ✅ 最终成绩和等级
- ✅ 教师评语

#### Step 3: 加入优秀成果库
```http
POST /api/v1/achievement/{id}/excellence
Authorization: Bearer {token}
Content-Type: application/json

{
  "reason": "成果质量优秀，具有典型示范意义"
}
```

**演示要点**:
- ✅ 管理员权限
- ✅ 优秀成果展示
- ✅ 供其他学生参考

---

### 场景5: 数据统计与分析

#### Step 1: 查看数据看板
```http
GET /api/v1/statistics/dashboard?year=2024
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 总体数据概览
- ✅ 状态分布
- ✅ 成绩分布
- ✅ 行业分布

#### Step 2: 按学院统计
```http
GET /api/v1/statistics/by-college?year=2024
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 各学院参与率
- ✅ 完成率对比
- ✅ 平均成绩
- ✅ 优秀人数

#### Step 3: 趋势分析
```http
GET /api/v1/statistics/trend?startYear=2021&endYear=2024
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 多年数据对比
- ✅ 参与率趋势
- ✅ 完成率趋势
- ✅ 成绩趋势

#### Step 4: 导出报表
```http
POST /api/v1/statistics/export
Authorization: Bearer {token}
Content-Type: application/json

{
  "type": "comprehensive",
  "format": "excel",
  "year": "2024"
}
```

**演示要点**:
- ✅ 支持Excel和PDF格式
- ✅ 返回下载链接
- ✅ 设置过期时间

---

### 场景6: 系统管理

#### Step 1: 用户管理
```http
GET /api/v1/system/users?role=student&page=1&pageSize=10
Authorization: Bearer {token}
```

**演示要点**:
- ✅ 用户列表查询
- ✅ 按角色筛选
- ✅ 关键词搜索

#### Step 2: 批量导入用户
```http
POST /api/v1/system/users/import
Authorization: Bearer {token}
Content-Type: application/json

{
  "fileUrl": "https://example.com/users.xlsx"
}
```

**演示要点**:
- ✅ Excel批量导入
- ✅ 返回成功和失败数量
- ✅ 失败原因说明

#### Step 3: 设置教师权限
```http
PUT /api/v1/system/permissions/teacher/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "managedColleges": ["计算机学院"],
  "managedMajors": ["软件工程"],
  "permissions": [
    "review_application",
    "review_diary",
    "evaluate_achievement"
  ]
}
```

**演示要点**:
- ✅ 设置管理范围
- ✅ 设置权限列表
- ✅ 细粒度权限控制

#### Step 4: 发送系统通知
```http
POST /api/v1/system/notifications/send
Authorization: Bearer {token}
Content-Type: application/json

{
  "targetType": "role",
  "targetValue": "student",
  "title": "实习系统维护通知",
  "content": "系统将于今晚22:00-24:00进行维护",
  "type": "system"
}
```

**演示要点**:
- ✅ 按角色发送
- ✅ 指定用户发送
- ✅ 全员发送

---

## 四、核心功能亮点

### 1. 完整的工作流管理 ✨
- 学生申报 → 教师审核 → 管理员审核 → 实习进行 → 成果提交 → 教师评价
- 每个环节状态清晰，流程可追溯

### 2. 智能预警机制 ✨
- 自动检测缺勤异常
- 自动检测日志逾期
- 分级预警处理
- 及时通知相关人员

### 3. 多维度统计分析 ✨
- 数据看板总览
- 按学院、专业统计
- 多年趋势分析
- 报表导出功能

### 4. 完善的权限控制 ✨
- 基于角色的访问控制(RBAC)
- 教师管理范围设置
- 细粒度权限配置
- JWT token安全认证

### 5. 高性能缓存机制 ✨
- Redis缓存用户信息
- 缓存字典数据
- Token缓存和失效
- 提升系统响应速度

### 6. 文件存储方案 ✨
- 阿里云OSS存储
- 支持直传和服务端上传
- 文件大小和格式验证
- CDN加速访问

---

## 五、技术亮点

### 1. 架构设计
- ✅ 清晰的分层架构
- ✅ RESTful API设计
- ✅ 统一响应格式
- ✅ 全局异常处理

### 2. 安全机制
- ✅ JWT认证
- ✅ BCrypt密码加密
- ✅ SQL注入防护
- ✅ XSS攻击防护

### 3. 性能优化
- ✅ Redis缓存
- ✅ 数据库索引优化
- ✅ 分页查询
- ✅ 异步处理

### 4. 可维护性
- ✅ 代码规范统一
- ✅ 注释文档完整
- ✅ 日志记录完善
- ✅ 配置外部化

---

## 六、演示注意事项

### 1. 准备工作
- ✅ 确保数据库和Redis正常运行
- ✅ 准备测试数据
- ✅ 准备Postman/Apifox测试集合
- ✅ 准备演示PPT

### 2. 演示顺序
1. 系统架构介绍
2. 核心功能演示
3. 技术亮点展示
4. 性能和安全说明
5. 部署方案介绍

### 3. 常见问题准备
- Q: 系统支持多少并发用户?
  - A: 经过优化，支持300+并发学生提交，100+并发教师审核

- Q: 数据安全如何保障?
  - A: JWT认证、密码加密、SQL注入防护、操作日志记录

- Q: 如何扩展新功能?
  - A: 清晰的分层架构，易于扩展新模块

- Q: 部署方式?
  - A: 支持传统部署和Docker部署

---

## 七、演示检查清单

### 启动前检查
- [ ] MySQL数据库已启动
- [ ] Redis服务已启动
- [ ] 应用配置文件已正确配置
- [ ] 测试数据已导入
- [ ] 应用已成功启动

### 功能检查
- [ ] 用户登录功能正常
- [ ] 实习申报功能正常
- [ ] 审核流程功能正常
- [ ] 打卡日志功能正常
- [ ] 成果提交功能正常
- [ ] 统计分析功能正常
- [ ] 系统管理功能正常

### 演示工具
- [ ] Postman/Apifox已安装
- [ ] 测试集合已导入
- [ ] 演示PPT已准备
- [ ] 演示环境已测试

---

## 八、联系方式

**技术支持**: 开发团队  
**文档更新**: 2024-12-15  
**版本**: v1.0

---

**祝演示成功! 🎉**
