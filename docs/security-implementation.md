# 安全实现文档

本文档详细说明了高校实习管理系统的安全实现措施。

## 1. SQL 注入防护

### 1.1 主要防护机制

**MyBatis Plus 参数化查询**
- 系统使用 MyBatis Plus 作为 ORM 框架
- 所有数据库操作都通过 `BaseMapper` 接口
- MyBatis Plus 自动使用 `PreparedStatement` 进行参数化查询
- 用户输入被作为参数传递，而不是拼接到 SQL 语句中

**示例：**
```java
// 安全的查询方式（MyBatis Plus 自动参数化）
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getUsername, username);  // 自动使用参数化查询
User user = userMapper.selectOne(wrapper);
```

### 1.2 辅助防护工具

**SqlInjectionValidator 工具类**
- 提供额外的验证层
- 检测常见的 SQL 注入模式
- 验证排序字段和表名的安全性

**使用示例：**
```java
// 验证排序字段
if (!SqlInjectionValidator.isValidOrderBy(orderBy)) {
    throw new BusinessException(ErrorCode.BAD_REQUEST, "非法的排序字段");
}

// 转义 LIKE 查询
String safeName = SqlInjectionValidator.escapeLike(name);
```

### 1.3 最佳实践

1. **永远不要拼接 SQL 语句**
   ```java
   // ❌ 错误示例
   String sql = "SELECT * FROM user WHERE username = '" + username + "'";
   
   // ✅ 正确示例
   wrapper.eq(User::getUsername, username);
   ```

2. **动态排序使用白名单**
   ```java
   // 验证排序字段是否在允许的列表中
   List<String> allowedFields = Arrays.asList("create_time", "update_time", "id");
   if (!allowedFields.contains(orderBy)) {
       throw new BusinessException(ErrorCode.BAD_REQUEST);
   }
   ```

3. **使用 MyBatis Plus 的条件构造器**
   ```java
   LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
   wrapper.like(User::getRealName, name)
          .eq(User::getRole, role)
          .orderByDesc(User::getCreateTime);
   ```

## 2. XSS 防护

### 2.1 输入过滤

**XssFilter 过滤器**
- 自动拦截所有 HTTP 请求
- 清理请求参数中的 XSS 攻击代码
- 检测并记录潜在的攻击尝试

**工作原理：**
```java
// XssFilter 自动包装请求
XssHttpServletRequestWrapper wrappedRequest = new XssHttpServletRequestWrapper(request);

// 重写 getParameter 方法，自动清理 XSS
@Override
public String getParameter(String name) {
    String value = super.getParameter(name);
    return cleanXss(value);
}
```

### 2.2 输出转义

**XssUtil 工具类**
- 提供 HTML 转义功能
- 清理 HTML 标签和脚本
- 检测危险字符

**使用示例：**
```java
// HTML 转义
String safe = XssUtil.escapeHtml(userInput);

// 移除 HTML 标签
String text = XssUtil.stripHtml(userInput);

// 综合清理
String cleaned = XssUtil.clean(userInput);

// 检测危险字符
if (XssUtil.containsDangerousChars(input)) {
    log.warn("检测到 XSS 攻击");
}
```

### 2.3 前端防护

**Content-Security-Policy**
```http
Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline'
```

### 2.4 最佳实践

1. **输入验证**
   - 验证数据类型、长度、格式
   - 使用白名单而不是黑名单
   - 拒绝包含危险字符的输入

2. **输出编码**
   - 在 HTML 上下文中使用 HTML 转义
   - 在 JavaScript 上下文中使用 JavaScript 转义
   - 在 URL 上下文中使用 URL 编码

3. **避免直接渲染用户输入**
   ```java
   // ❌ 错误示例
   response.getWriter().write("<div>" + userInput + "</div>");
   
   // ✅ 正确示例
   response.getWriter().write("<div>" + XssUtil.escapeHtml(userInput) + "</div>");
   ```

## 3. 敏感信息加密

### 3.1 密码加密

**BCrypt 算法**
- 使用 Spring Security 的 BCryptPasswordEncoder
- 强度因子设置为 10（默认）
- 每次加密生成不同的盐值
- 密码不可逆，只能验证

**使用示例：**
```java
@Autowired
private BCryptPasswordEncoder passwordEncoder;

// 加密密码
String hashedPassword = passwordEncoder.encode(plainPassword);

// 验证密码
boolean matches = passwordEncoder.matches(plainPassword, hashedPassword);
```

### 3.2 其他敏感数据加密

**EncryptionUtil 工具类**
- 使用 AES 算法加密
- 支持自定义密钥
- 提供数据脱敏功能

**使用示例：**
```java
// AES 加密
String encrypted = EncryptionUtil.encrypt(sensitiveData);
String decrypted = EncryptionUtil.decrypt(encrypted);

// 手机号脱敏
String masked = EncryptionUtil.maskPhone("13812345678");  // 138****5678

// 身份证号脱敏
String masked = EncryptionUtil.maskIdCard("110101199001011234");  // 110101********1234

// 邮箱脱敏
String masked = EncryptionUtil.maskEmail("user@example.com");  // use***@example.com
```

### 3.3 JWT Token 安全

**Token 管理**
- Token 有效期：24 小时
- Refresh Token 有效期：7 天
- Token 存储在 Redis 中，支持主动失效
- 使用 HMAC-SHA256 签名算法

**配置示例：**
```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000  # 24 hours
  refresh-expiration: 604800000  # 7 days
```

### 3.4 最佳实践

1. **永远不要存储明文密码**
   ```java
   // ❌ 错误示例
   user.setPassword(plainPassword);
   
   // ✅ 正确示例
   user.setPassword(passwordEncoder.encode(plainPassword));
   ```

2. **敏感数据加密存储**
   ```java
   // 加密身份证号
   String encryptedIdCard = EncryptionUtil.encrypt(idCard);
   user.setIdCard(encryptedIdCard);
   ```

3. **日志中不要记录敏感信息**
   ```java
   // ❌ 错误示例
   log.info("用户密码: {}", password);
   
   // ✅ 正确示例
   log.info("用户登录: {}", username);
   ```

## 4. 操作日志

### 4.1 OperationLog 注解

**使用方式：**
```java
@OperationLog(value = "用户登录", type = "AUTH")
@PostMapping("/login")
public Result<LoginResponse> login(@RequestBody LoginRequest request) {
    // ...
}
```

### 4.2 OperationLogAspect 切面

**自动记录内容：**
- 用户 ID 和用户名
- 操作描述
- 方法名
- 请求参数
- IP 地址
- 操作时间

**工作流程：**
1. 拦截带有 `@OperationLog` 注解的方法
2. 从 JWT Token 中提取用户信息
3. 获取请求参数和 IP 地址
4. 异步保存到数据库

### 4.3 关键操作记录

建议为以下操作添加日志：
- 用户登录/登出
- 创建/修改/删除重要数据
- 审核操作
- 权限变更
- 系统配置修改

**示例：**
```java
@OperationLog(value = "审核实习申报", type = "REVIEW")
@PostMapping("/review/{id}")
public Result<Void> review(@PathVariable Long id, @RequestBody ReviewRequest request) {
    // ...
}
```

## 5. 认证与授权

### 5.1 JWT 认证流程

1. **登录**
   - 用户提交用户名、密码、角色
   - 验证凭证
   - 生成 JWT Token
   - 将 Token 存储到 Redis

2. **访问受保护资源**
   - 客户端在请求头中携带 Token
   - JwtAuthenticationFilter 验证 Token
   - 从 Token 中提取用户信息
   - 检查权限

3. **登出**
   - 从 Redis 中删除 Token
   - Token 立即失效

### 5.2 基于角色的访问控制

**角色定义：**
- `student`: 学生
- `teacher`: 教师
- `admin`: 管理员

**权限检查：**
```java
// 在 Controller 中检查角色
String role = (String) request.getAttribute("role");
if (!"admin".equals(role)) {
    throw new BusinessException(ErrorCode.NO_PERMISSION);
}
```

### 5.3 最佳实践

1. **Token 安全传输**
   ```http
   Authorization: Bearer <token>
   ```

2. **Token 刷新机制**
   - 在 Token 即将过期时自动刷新
   - 避免用户频繁登录

3. **多设备登录控制**
   - 可选：限制同一用户只能在一个设备登录
   - 通过 Redis 存储设备信息

## 6. 其他安全措施

### 6.1 CORS 配置

```java
@Bean
public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowCredentials(true);
    config.addAllowedOriginPattern("*");
    config.addAllowedHeader("*");
    config.addAllowedMethod("*");
    // ...
}
```

### 6.2 文件上传安全

**限制措施：**
- 文件大小限制：10MB
- 文件类型白名单：pdf, doc, docx, jpg, png, etc.
- 文件名清理：移除特殊字符
- 使用 OSS 存储，避免直接访问服务器文件系统

**配置示例：**
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

### 6.3 请求频率限制

**建议实现：**
- 使用 Redis 记录请求次数
- 限制每个 IP 的请求频率
- 防止暴力破解和 DDoS 攻击

### 6.4 HTTPS 传输加密

**生产环境配置：**
```yaml
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: your-password
    key-store-type: PKCS12
```

## 7. 安全检查清单

### 开发阶段
- [ ] 所有数据库操作使用参数化查询
- [ ] 用户输入经过 XSS 过滤
- [ ] 敏感信息加密存储
- [ ] 关键操作记录日志
- [ ] 实现认证和授权机制

### 测试阶段
- [ ] SQL 注入测试
- [ ] XSS 攻击测试
- [ ] 认证绕过测试
- [ ] 权限提升测试
- [ ] 敏感信息泄露测试

### 部署阶段
- [ ] 启用 HTTPS
- [ ] 配置防火墙
- [ ] 限制数据库访问
- [ ] 定期备份数据
- [ ] 监控异常日志

## 8. 应急响应

### 8.1 发现安全漏洞

1. 立即评估影响范围
2. 临时禁用受影响的功能
3. 修复漏洞
4. 测试修复效果
5. 部署更新

### 8.2 数据泄露

1. 确认泄露范围
2. 通知受影响用户
3. 强制重置密码
4. 审查访问日志
5. 加强安全措施

### 8.3 恶意攻击

1. 记录攻击特征
2. 封禁攻击源 IP
3. 分析攻击方式
4. 修复安全漏洞
5. 加强监控

## 9. 参考资源

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security 文档](https://spring.io/projects/spring-security)
- [MyBatis 安全指南](https://mybatis.org/mybatis-3/zh/index.html)
- [JWT 最佳实践](https://tools.ietf.org/html/rfc8725)

## 10. 总结

本系统实现了多层次的安全防护：

1. **数据层**：MyBatis Plus 参数化查询防止 SQL 注入
2. **应用层**：XSS 过滤、输入验证、输出转义
3. **传输层**：HTTPS 加密、JWT Token 认证
4. **存储层**：BCrypt 密码加密、AES 敏感数据加密
5. **审计层**：操作日志记录、异常监控

通过这些措施，系统能够有效防御常见的安全威胁，保护用户数据安全。
