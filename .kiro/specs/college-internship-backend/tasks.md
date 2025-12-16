# Implementation Plan

- [ ] 1. 项目初始化与基础配置





  - 初始化 Spring Boot 项目结构
  - 配置 Maven 依赖(Spring Boot, MyBatis Plus, Redis, OSS, JWT等)
  - 配置 application.yml (数据库、Redis、OSS连接信息)
  - 创建基础包结构
  - _Requirements: 所有模块基础_

- [x] 2. 数据库设计与初始化





  - 创建 MySQL 数据库
  - 执行 SQL 脚本创建15张核心表
  - 插入基础数据(学院、专业、行业字典)
  - 创建测试用户数据
  - _Requirements: 12.1, 11.1, 11.2, 11.3_

- [x] 3. 公共组件开发




- [x] 3.1 统一响应封装


  - 创建 Result 类封装统一响应格式
  - 创建 PageResult 类封装分页响应
  - _Requirements: 13.1-13.5_



- [x] 3.2 全局异常处理

  - 创建 BusinessException 自定义异常
  - 创建 ErrorCode 枚举定义错误码

  - 创建 GlobalExceptionHandler 全局异常处理器
  - _Requirements: 13.2-13.5_

- [x] 3.3 实体类与 DTO 创建

  - 创建 User, InternshipApplication 等15个实体类
  - 创建对应的 Request DTO 和 Response DTO
  - 使用 Lombok 简化代码
  - _Requirements: 所有模块_

- [x] 4. JWT 认证与授权模块




- [x] 4.1 JWT 工具类开发


  - 创建 JwtTokenProvider 生成和验证 token
  - 配置 JWT 密钥和过期时间
  - _Requirements: 1.1, 1.3_

- [x] 4.2 认证过滤器开发


  - 创建 JwtAuthenticationFilter 拦截请求验证 token
  - 配置过滤器链
  - _Requirements: 1.3, 1.4_

- [x] 4.3 用户认证接口


  - 实现 POST /api/v1/auth/login 登录接口
  - 实现 POST /api/v1/auth/logout 登出接口
  - 实现密码 BCrypt 加密
  - _Requirements: 1.1, 1.2, 1.5, 12.1_

- [x] 4.4 用户信息管理接口


  - 实现 GET /api/v1/user/profile 获取用户信息
  - 实现 PUT /api/v1/user/profile 更新用户信息
  - 实现 PUT /api/v1/user/password 修改密码
  - _Requirements: 8.5_


- [x] 5. 实习申报模块



- [x] 5.1 申报 Mapper 和 Service


  - 创建 InternshipApplicationMapper
  - 创建 InternshipApplicationService 实现业务逻辑
  - _Requirements: 2.1-2.5_

- [x] 5.2 申报接口实现


  - 实现 POST /api/v1/internship/application 创建申报
  - 实现 GET /api/v1/internship/application/{id} 获取详情
  - 实现 GET /api/v1/internship/application/list 获取列表
  - 实现 PUT /api/v1/internship/application/{id} 修改申报
  - 实现 DELETE /api/v1/internship/application/{id} 撤销申报
  - _Requirements: 2.1-2.5_

- [x] 5.3 申报文档关联


  - 创建 ApplicationDocumentMapper
  - 实现文档与申报的关联保存和查询
  - _Requirements: 2.1, 2.2_


- [x] 6. 审核管理模块




- [x] 6.1 审核 Service 开发


  - 创建 ReviewService 实现审核业务逻辑
  - 创建 ReviewHistoryMapper 记录审核历史
  - _Requirements: 3.1-3.5_

- [x] 6.2 审核接口实现


  - 实现 GET /api/v1/review/applications 获取待审核列表
  - 实现 POST /api/v1/review/application/{id}/teacher-review 教师审核
  - 实现 POST /api/v1/review/application/{id}/admin-review 管理员审核
  - 实现 POST /api/v1/review/applications/batch 批量审核
  - _Requirements: 3.1-3.5_

- [x] 7. 实习过程管理模块




- [x] 7.1 打卡功能实现


  - 创建 CheckinMapper 和 CheckinService
  - 实现 POST /api/v1/process/checkin 提交打卡
  - 实现 GET /api/v1/process/checkin/list 获取打卡列表(含统计)
  - _Requirements: 4.1, 4.3_

- [x] 7.2 日志功能实现


  - 创建 DiaryMapper 和 DiaryService
  - 实现 POST /api/v1/process/diary 提交日志
  - 实现 GET /api/v1/process/diary/list 获取日志列表
  - 实现 GET /api/v1/process/diary/{id} 获取日志详情
  - 实现 POST /api/v1/process/diary/{id}/review 批阅日志
  - _Requirements: 4.2, 4.4, 4.5_

- [x] 7.3 异常预警功能


  - 创建 WarningMapper 和 WarningService
  - 实现预警自动生成逻辑(定时任务)
  - 实现 GET /api/v1/process/warnings 获取预警列表
  - 实现 POST /api/v1/process/warning/{id}/handle 处理预警
  - _Requirements: 5.1-5.5_


- [x] 8. 实习成果管理模块



- [x] 8.1 成果 Mapper 和 Service


  - 创建 AchievementMapper 和 AchievementService
  - 创建 AchievementDocumentMapper
  - _Requirements: 6.1-6.5_

- [x] 8.2 成果接口实现


  - 实现 POST /api/v1/achievement/submit 提交成果
  - 实现 GET /api/v1/achievement/{id} 获取成果详情
  - 实现 GET /api/v1/achievement/list 获取成果列表
  - 实现 POST /api/v1/achievement/{id}/evaluate 评价成果
  - 实现 POST /api/v1/achievement/{id}/excellence 加入优秀成果库
  - 实现 GET /api/v1/achievement/excellence/list 获取优秀成果库
  - _Requirements: 6.1-6.5_

- [x] 9. 数据统计分析模块




- [x] 9.1 统计 Service 开发


  - 创建 StatisticsService 实现统计逻辑
  - 创建复杂 SQL 查询实现数据聚合
  - _Requirements: 7.1-7.5_

- [x] 9.2 统计接口实现


  - 实现 GET /api/v1/statistics/dashboard 获取数据看板
  - 实现 GET /api/v1/statistics/by-college 按学院统计
  - 实现 GET /api/v1/statistics/by-major 按专业统计
  - 实现 GET /api/v1/statistics/trend 获取趋势数据
  - _Requirements: 7.1-7.4_

- [x] 9.3 报表导出功能


  - 集成 EasyExcel 实现 Excel 导出
  - 实现 POST /api/v1/statistics/export 导出报表
  - _Requirements: 7.5_


- [x] 10. 文件上传模块



- [x] 10.1 阿里云 OSS 配置



  - 配置 OSS 连接信息(AccessKey, Bucket等)
  - 创建 OssUtil 工具类
  - 创建 OssService 封装上传逻辑
  - _Requirements: 9.1, 9.2_

- [x] 10.2 文件上传接口


  - 实现 GET /api/v1/file/upload-token 获取上传凭证
  - 实现 POST /api/v1/file/upload 上传文件
  - 实现文件大小和格式验证
  - _Requirements: 9.1-9.5_

- [x] 11. 系统管理模块







- [x] 11.1 用户管理接口

  - 实现 GET /api/v1/system/users 获取用户列表
  - 实现 POST /api/v1/system/users 创建用户


  - 实现 POST /api/v1/system/users/import 批量导入用户
  - _Requirements: 8.1-8.3_

- [x] 11.2 权限管理接口


  - 创建 TeacherPermissionMapper 和 Service
  - 实现 GET /api/v1/system/permissions/teacher/{id} 获取教师权限
  - 实现 PUT /api/v1/system/permissions/teacher/{id} 设置教师权限
  - _Requirements: 8.4_

- [x] 11.3 通知管理接口

  - 创建 NotificationMapper 和 NotificationService
  - 实现 GET /api/v1/system/notifications 获取消息列表
  - 实现 PUT /api/v1/system/notifications/{id}/read 标记已读
  - 实现 POST /api/v1/system/notifications/send 发送通知
  - 实现状态变更自动通知逻辑
  - _Requirements: 10.1-10.5_

- [x] 11.4 系统配置接口


  - 创建 SystemConfigMapper 和 Service
  - 实现 GET /api/v1/system/config 获取系统配置
  - 实现 PUT /api/v1/system/config 更新系统配置
  - _Requirements: 11.4, 11.5_

- [x] 12. 数据字典模块




- [x] 12.1 字典接口实现


  - 创建 CollegeMapper 和 MajorMapper
  - 实现 GET /api/v1/dictionary/colleges 获取学院列表
  - 实现 GET /api/v1/dictionary/majors 获取专业列表
  - 实现 GET /api/v1/dictionary/industries 获取行业列表
  - _Requirements: 11.1-11.3_

- [ ] 13. 操作日志与安全






- [x] 13.1 操作日志切面

  - 创建 @OperationLog 注解
  - 创建 OperationLogAspect 切面记录操作
  - 创建 OperationLogMapper 保存日志
  - _Requirements: 12.3_


- [x] 13.2 安全加固


  - 实现 SQL 注入防护(MyBatis 参数化)
  - 实现 XSS 防护(输入过滤和输出转义)
  - 实现敏感信息加密存储
  - _Requirements: 12.1, 12.2, 12.4, 12.5_

- [x] 14. Redis 缓存集成





  - 配置 Redis 连接
  - 缓存用户信息、字典数据
  - 缓存 JWT token 实现主动失效
  - 设置合理的过期策略
  - _Requirements: 性能优化_

- [ ] 15. API 文档集成
  - 集成 Knife4j (Swagger)
  - 为所有接口添加 API 文档注解
  - 配置 Swagger UI 访问路径
  - _Requirements: 开发辅助_

- [ ]* 16. 单元测试编写
  - 为核心 Service 编写单元测试
  - 使用 Mockito 模拟依赖
  - 测试覆盖率达到 80%
  - _Requirements: 测试策略_

- [ ]* 17. 集成测试与 API 测试
  - 编写集成测试用例
  - 使用 Postman/Apifox 测试所有接口
  - 验证正常流程和异常情况
  - _Requirements: 测试策略_

- [ ]* 18. 性能测试与优化
  - 使用 JMeter 进行压力测试
  - 测试 300 并发学生提交场景
  - 测试 100 并发教师审核场景
  - 根据测试结果进行性能优化
  - _Requirements: 5.1 性能需求_

- [x] 19. 部署准备





  - 编写部署文档
  - 准备生产环境配置文件
  - 编写数据库初始化脚本
  - 准备测试数据导入脚本
  - _Requirements: 项目交付_

- [ ] 20. 最终验收





  - 确保所有接口严格按照接口文档实现
  - 验证所有功能正常运行
  - 检查代码质量和规范
  - 准备项目演示
  - _Requirements: 所有需求_
