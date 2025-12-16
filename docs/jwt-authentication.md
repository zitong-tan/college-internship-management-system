# JWT 认证与授权模块文档

## 概述

本模块实现了基于 JWT (JSON Web Token) 的用户认证和授权功能,包括用户登录、登出、token 验证和用户信息管理。

## 核心组件

### 1. JwtTokenProvider (JWT Token 工具类)

**位置**: `com.software.collegeinternshipmanagementsystem.util.JwtTokenProvider`

**功能**:
- 生成访问 token (有效期 24 小时)
- 生成刷新 token (有效期 7 天)
- 验证 token 有效性
- 从 token 中提取用户信息 (userId, username, role)
- 检查 token 是否过期

**配置参数** (application.yml):
```yaml
jwt:
  secret: college-internship-management-system-jwt-secret-key-2024
  expiration: 86400000  # 24小时(毫秒)
  refresh-expiration: 604800000  # 7天(毫秒)
```

### 2. JwtAuthenticationFilter (JWT 认证过滤器)

**位置**: `com.software.collegeinternshipmanagementsystem.filter.JwtAuthenticationFilter`

**功能**:
- 拦截所有 HTTP 请求
- 从请求头中提取 JWT token
- 验证 token 有效性
- 检查 token 是否在 Redis 缓存中(已登出的 token 会被移除)
- 将用户信息注入到请求属性中

**公开路径** (无需认证):
- `/auth/login` - 登录接口
- `/doc.html` - Swagger 文档
- `/swagger/**` - Swagger 资源
- `/v3/api-docs/**` - OpenAPI 文档

**请求头格式**:
```
Authorization: Bearer <token>
```

### 3. AuthService (认证服务)

**位置**: `com.software.collegeinternshipmanagementsystem.service.impl.AuthServiceImpl`

**功能**:
- 用户登录验证
- 密码 BCrypt 加密验证
- 生成 JWT token
- Token 缓存到 Redis
- 用户登出(清除 Redis 缓存)

### 4. UserService (用户信息服务)

**位置**: `com.software.collegeinternshipmanagementsystem.service.impl.UserServiceImpl`

**功能**:
- 获取用户信息
- 更新用户资料
- 修改密码

## API 接口

### 1. 用户登录

**接口**: `POST /api/v1/auth/login`

**请求体**:
```json
{
  "username": "student001",
  "password": "123456",
  "role": "student"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "student001",
      "realName": "张三",
      "role": "student",
      "studentId": "2021001",
      "college": "计算机学院",
      "major": "软件工程",
      "email": "zhangsan@example.com",
      "phone": "13800138000"
    }
  },
  "timestamp": "2024-12-15 10:30:00"
}
```

### 2. 用户登出

**接口**: `POST /api/v1/auth/logout`

**请求头**:
```
Authorization: Bearer <token>
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": null,
  "timestamp": "2024-12-15 10:35:00"
}
```

### 3. 获取用户信息

**接口**: `GET /api/v1/user/profile`

**请求头**:
```
Authorization: Bearer <token>
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "student001",
    "realName": "张三",
    "role": "student",
    "studentId": "2021001",
    "college": "计算机学院",
    "major": "软件工程",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "avatar": "https://example.com/avatar.jpg"
  },
  "timestamp": "2024-12-15 10:40:00"
}
```

### 4. 更新用户信息

**接口**: `PUT /api/v1/user/profile`

**请求头**:
```
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "realName": "张三",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "avatar": "https://example.com/new-avatar.jpg"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "student001",
    "realName": "张三",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "avatar": "https://example.com/new-avatar.jpg"
  },
  "timestamp": "2024-12-15 10:45:00"
}
```

### 5. 修改密码

**接口**: `PUT /api/v1/user/password`

**请求头**:
```
Authorization: Bearer <token>
```

**请求体**:
```json
{
  "oldPassword": "123456",
  "newPassword": "newpassword123"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": null,
  "timestamp": "2024-12-15 10:50:00"
}
```

## 错误码

| 错误码 | 说明 |
|--------|------|
| 401 | 未授权 - token 缺失或无效 |
| 1001 | 用户名或密码错误 |
| 1002 | Token 已过期 |
| 1003 | 无访问权限 |
| 4001 | 数据不存在 |

## 安全特性

### 1. 密码加密
- 使用 BCrypt 算法加密密码
- 强度因子: 10
- 密码不可逆,即使数据库泄露也无法还原原始密码

### 2. Token 管理
- Token 存储在 Redis 中,支持主动失效
- 登出时清除 Redis 中的 token
- Token 过期后自动失效

### 3. 请求验证
- 所有受保护的接口都需要有效的 JWT token
- Token 在每次请求时都会被验证
- 无效或过期的 token 会被拒绝

## 使用示例

### 前端集成示例 (JavaScript)

```javascript
// 1. 登录
async function login(username, password, role) {
  const response = await fetch('/api/v1/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password, role })
  });
  
  const result = await response.json();
  
  if (result.code === 200) {
    // 保存 token
    localStorage.setItem('token', result.data.token);
    localStorage.setItem('userInfo', JSON.stringify(result.data.userInfo));
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 2. 发送认证请求
async function fetchWithAuth(url, options = {}) {
  const token = localStorage.getItem('token');
  
  const response = await fetch(url, {
    ...options,
    headers: {
      ...options.headers,
      'Authorization': `Bearer ${token}`
    }
  });
  
  return response.json();
}

// 3. 获取用户信息
async function getUserProfile() {
  return fetchWithAuth('/api/v1/user/profile');
}

// 4. 登出
async function logout() {
  await fetchWithAuth('/api/v1/auth/logout', { method: 'POST' });
  localStorage.removeItem('token');
  localStorage.removeItem('userInfo');
}
```

## 测试

### 单元测试

运行密码加密测试:
```bash
mvn test -Dtest=PasswordEncoderTest
```

运行 JWT Token 测试:
```bash
mvn test -Dtest=JwtTokenProviderTest
```

### 生成测试密码

使用 PasswordUtil 工具类生成加密密码:
```bash
mvn exec:java -Dexec.mainClass="com.software.collegeinternshipmanagementsystem.util.PasswordUtil"
```

## 配置说明

### Redis 配置

确保 Redis 服务正常运行,并在 application.yml 中配置:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your-password
      database: 0
```

### JWT 配置

在 application.yml 中配置 JWT 参数:

```yaml
jwt:
  secret: your-secret-key-here  # 建议使用至少 32 位的随机字符串
  expiration: 86400000  # token 有效期(毫秒)
  refresh-expiration: 604800000  # 刷新 token 有效期(毫秒)
```

## 注意事项

1. **密钥安全**: JWT secret 应该使用强随机字符串,不要使用默认值
2. **HTTPS**: 生产环境必须使用 HTTPS 传输 token
3. **Token 存储**: 前端应该安全存储 token,避免 XSS 攻击
4. **过期处理**: 前端应该处理 token 过期的情况,提示用户重新登录
5. **Redis 依赖**: 系统依赖 Redis 进行 token 管理,确保 Redis 服务可用

## 后续优化建议

1. 实现 Refresh Token 自动刷新机制
2. 添加登录失败次数限制
3. 实现多设备登录管理
4. 添加登录日志记录
5. 实现基于角色的细粒度权限控制
