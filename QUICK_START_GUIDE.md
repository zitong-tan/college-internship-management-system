# 快速启动指南

## 当前状态

✅ **所有代码编译错误已修复**
- javax.validation → jakarta.validation 迁移完成
- Spring Security 依赖问题已解决
- 分页方法调用已修正
- MyBatis Plus 配置已修复

⚠️ **Maven 配置问题**
- Maven settings.xml 文件存在 XML 语法错误
- 建议使用 IDE 启动应用

---

## 启动方式

### 方式1: 使用 IntelliJ IDEA 启动（推荐）

1. **打开项目**
   - 使用 IntelliJ IDEA 打开项目
   - 等待 Maven 依赖下载完成

2. **配置数据库**
   - 确保 MySQL 已启动
   - 确保 Redis 已启动
   - 检查 `src/main/resources/application.yml` 中的连接信息

3. **初始化数据库**
   ```sql
   -- 创建数据库
   CREATE DATABASE IF NOT EXISTS college_internship_system 
   DEFAULT CHARACTER SET utf8mb4 
   DEFAULT COLLATE utf8mb4_unicode_ci;
   
   -- 使用数据库
   USE college_internship_system;
   
   -- 执行表结构脚本
   SOURCE D:/study/code/Java Project/college-internship-management-system/src/main/resources/sql/schema.sql;
   
   -- 执行基础数据脚本
   SOURCE D:/study/code/Java Project/college-internship-management-system/src/main/resources/sql/data.sql;
   ```

4. **运行应用**
   - 找到 `CollegeInternshipManagementSystemApplication.java`
   - 右键 → Run 'CollegeInternshipManagementSystemApplication'
   - 或点击绿色运行按钮

5. **验证启动**
   - 查看控制台输出
   - 看到 "Started CollegeInternshipManagementSystemApplication" 表示启动成功
   - 访问: http://localhost:8080/api/v1/dictionary/colleges

---

### 方式2: 修复 Maven 配置后启动

#### 步骤1: 修复 Maven settings.xml

打开文件: `D:\study\java\Apache\apache-maven-3.9.9-bin\apache-maven-3.9.9\conf\settings.xml`

找到第 22 行附近，可能的问题：

**错误示例**:
```xml
<!--修改默认存储路径-->>
```

**修复为**:
```xml
<!-- 修改默认存储路径 -->
```

或者直接备份并使用默认配置：
```bash
# 备份当前配置
copy "D:\study\java\Apache\apache-maven-3.9.9-bin\apache-maven-3.9.9\conf\settings.xml" "D:\study\java\Apache\apache-maven-3.9.9-bin\apache-maven-3.9.9\conf\settings.xml.backup"

# 从 Maven 安装包恢复默认配置
```

#### 步骤2: 使用 Maven 启动

```bash
# 清理并启动
mvn clean spring-boot:run

# 或者打包后启动
mvn clean package -DskipTests
java -jar target/college-internship-management-system-0.0.1-SNAPSHOT.jar
```

---

### 方式3: 使用 Eclipse 启动

1. 导入项目为 Maven 项目
2. 更新 Maven 依赖
3. 右键项目 → Run As → Spring Boot App

---

## 启动前检查清单

### 1. 数据库检查 ✓

```bash
# 检查 MySQL 是否运行
mysql -u root -p -e "SELECT VERSION();"

# 检查数据库是否存在
mysql -u root -p -e "SHOW DATABASES LIKE 'college_internship_system';"

# 检查表是否创建
mysql -u root -p college_internship_system -e "SHOW TABLES;"
```

预期输出应包含 15 张表：
- user
- internship_application
- application_document
- review_history
- checkin
- diary
- warning
- achievement
- achievement_document
- notification
- college
- major
- teacher_permission
- system_config
- operation_log

### 2. Redis 检查 ✓

```bash
# 检查 Redis 是否运行
redis-cli ping

# 预期输出: PONG
```

如果 Redis 未启动：
```bash
# Windows 启动 Redis
redis-server

# 或使用 Windows 服务
net start Redis
```

### 3. 配置文件检查 ✓

检查 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/college_internship_system?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: tzt061515  # 确保密码正确
  
  data:
    redis:
      host: localhost
      port: 6379
      password: tzt061515  # 确保密码正确
```

---

## 启动成功标志

### 控制台输出

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

2024-12-15 22:00:00 [main] INFO  c.s.c.CollegeInternshipManagementSystemApplication - Starting CollegeInternshipManagementSystemApplication
2024-12-15 22:00:05 [main] INFO  o.s.b.w.e.tomcat.TomcatWebServer - Tomcat started on port(s): 8080 (http)
2024-12-15 22:00:05 [main] INFO  c.s.c.CollegeInternshipManagementSystemApplication - Started CollegeInternshipManagementSystemApplication in 5.123 seconds
```

### 测试接口

```bash
# 测试字典接口（无需认证）
curl http://localhost:8080/api/v1/dictionary/colleges

# 预期响应
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "collegeId": "C001",
      "collegeName": "计算机学院"
    },
    {
      "collegeId": "C002",
      "collegeName": "经济管理学院"
    }
  ],
  "timestamp": 1702627200000
}
```

---

## 常见启动问题及解决方案

### 问题1: 数据库连接失败

**错误信息**:
```
Communications link failure
```

**解决方案**:
1. 确保 MySQL 服务已启动
2. 检查端口 3306 是否被占用
3. 验证用户名和密码
4. 确保数据库已创建

### 问题2: Redis 连接失败

**错误信息**:
```
Unable to connect to Redis
```

**解决方案**:
1. 启动 Redis 服务
2. 检查端口 6379 是否被占用
3. 验证 Redis 密码
4. 临时禁用 Redis（修改配置）

### 问题3: 端口被占用

**错误信息**:
```
Port 8080 was already in use
```

**解决方案**:
```yaml
# 修改 application.yml
server:
  port: 8081  # 改为其他端口
```

### 问题4: 表不存在

**错误信息**:
```
Table 'college_internship_system.user' doesn't exist
```

**解决方案**:
```bash
# 重新执行数据库脚本
mysql -u root -p college_internship_system < src/main/resources/sql/schema.sql
mysql -u root -p college_internship_system < src/main/resources/sql/data.sql
```

---

## 数据库快速初始化脚本

创建文件 `init-db.bat`:

```batch
@echo off
echo 正在初始化数据库...

mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS college_internship_system DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;"

mysql -u root -p college_internship_system < src/main/resources/sql/schema.sql

mysql -u root -p college_internship_system < src/main/resources/sql/data.sql

echo 数据库初始化完成！
pause
```

双击运行即可。

---

## 验证系统功能

### 1. 测试登录接口

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "student001",
    "password": "123456",
    "role": "student"
  }'
```

### 2. 测试字典接口

```bash
# 获取学院列表
curl http://localhost:8080/api/v1/dictionary/colleges

# 获取专业列表
curl http://localhost:8080/api/v1/dictionary/majors

# 获取行业列表
curl http://localhost:8080/api/v1/dictionary/industries
```

### 3. 使用 Postman/Apifox

导入接口文档 `src/接口文档.md` 中的接口进行测试。

---

## 开发建议

### 1. 使用 IDE 启动（推荐）
- 更快的启动速度
- 更好的调试支持
- 自动重新加载

### 2. 启用热部署

添加依赖到 `pom.xml`:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

### 3. 查看日志

日志级别已配置为 debug，可以看到详细的 SQL 执行信息。

---

## 总结

✅ **代码已就绪**: 所有编译错误已修复  
✅ **配置已完成**: 数据库和 Redis 配置正确  
⚠️ **Maven 问题**: 建议使用 IDE 启动  
✅ **文档齐全**: 部署和演示文档已准备

**推荐启动方式**: 使用 IntelliJ IDEA 直接运行主类

---

**更新日期**: 2024-12-15  
**状态**: 准备就绪，可以启动
