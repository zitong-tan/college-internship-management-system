# 高校实习管理系统部署指南

## 目录
- [系统要求](#系统要求)
- [环境准备](#环境准备)
- [数据库部署](#数据库部署)
- [应用部署](#应用部署)
- [配置说明](#配置说明)
- [启动与停止](#启动与停止)
- [健康检查](#健康检查)
- [故障排查](#故障排查)

## 系统要求

### 硬件要求
- **CPU**: 4核及以上
- **内存**: 8GB及以上
- **磁盘**: 100GB及以上可用空间
- **网络**: 稳定的网络连接

### 软件要求
- **操作系统**: Linux (推荐 Ubuntu 20.04+ / CentOS 7+) 或 Windows Server
- **Java**: JDK 17 或更高版本
- **MySQL**: 8.0 或更高版本
- **Redis**: 7.0 或更高版本
- **Maven**: 3.8+ (用于构建)

## 环境准备

### 1. 安装 Java 17

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk -y
java -version
```

#### Linux (CentOS/RHEL)
```bash
sudo yum install java-17-openjdk-devel -y
java -version
```

#### Windows
下载并安装 Oracle JDK 17 或 OpenJDK 17
- 官网: https://www.oracle.com/java/technologies/downloads/
- 配置 JAVA_HOME 环境变量

### 2. 安装 MySQL 8.0

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install mysql-server -y
sudo systemctl start mysql
sudo systemctl enable mysql
sudo mysql_secure_installation
```

#### Linux (CentOS/RHEL)
```bash
sudo yum install mysql-server -y
sudo systemctl start mysqld
sudo systemctl enable mysqld
# 获取临时密码
sudo grep 'temporary password' /var/log/mysqld.log
sudo mysql_secure_installation
```

#### Windows
下载并安装 MySQL 8.0
- 官网: https://dev.mysql.com/downloads/mysql/
- 使用 MySQL Installer 进行安装

### 3. 安装 Redis 7.0

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install redis-server -y
sudo systemctl start redis-server
sudo systemctl enable redis-server
```

#### Linux (CentOS/RHEL)
```bash
sudo yum install redis -y
sudo systemctl start redis
sudo systemctl enable redis
```

#### Windows
下载 Redis for Windows
- GitHub: https://github.com/tporadowski/redis/releases
- 或使用 WSL2 安装 Linux 版本

### 4. 安装 Maven (可选,用于构建)

#### Linux
```bash
sudo apt install maven -y  # Ubuntu/Debian
sudo yum install maven -y  # CentOS/RHEL
mvn -version
```

#### Windows
下载并安装 Maven
- 官网: https://maven.apache.org/download.cgi
- 配置 MAVEN_HOME 和 PATH 环境变量

## 数据库部署

### 1. 创建数据库用户

```sql
-- 登录 MySQL
mysql -u root -p

-- 创建数据库用户
CREATE USER 'internship_user'@'localhost' IDENTIFIED BY 'your_secure_password';
CREATE USER 'internship_user'@'%' IDENTIFIED BY 'your_secure_password';

-- 授予权限
GRANT ALL PRIVILEGES ON college_internship_system.* TO 'internship_user'@'localhost';
GRANT ALL 
PRIVILEGES ON college_internship_system.* TO 'internship_user'@'%';
FLUSH PRIVILEGES;
```

### 2. 执行数据库初始化脚本

```bash
# 进入项目目录
cd /path/to/college-internship-management-system

# 执行初始化脚本 (创建数据库和表结构)
mysql -u root -p < deployment/init-database.sql

# 或者分步执行
mysql -u root -p < src/main/resources/sql/schema.sql
mysql -u root -p < src/main/resources/sql/data.sql
```

### 3. 验证数据库

```bash
# 登录数据库
mysql -u internship_user -p college_internship_system

# 查看表
SHOW TABLES;

# 查看用户数据
SELECT id, username, real_name, role FROM user;
```

## 应用部署

### 方式一: JAR 包部署 (推荐)

#### 1. 构建应用

```bash
# 进入项目目录
cd /path/to/college-internship-management-system

# 使用 Maven 构建
mvn clean package -DskipTests

# 构建完成后,JAR 包位于 target 目录
ls -lh target/*.jar
```

#### 2. 准备部署目录

```bash
# 创建部署目录
sudo mkdir -p /opt/internship-system
sudo mkdir -p /opt/internship-system/logs
sudo mkdir -p /opt/internship-system/config

# 复制 JAR 包
sudo cp target/college-internship-management-system-0.0.1-SNAPSHOT.jar /opt/internship-system/app.jar

# 复制生产配置文件
sudo cp deployment/application-prod.yml /opt/internship-system/config/
```

#### 3. 配置生产环境

编辑 `/opt/internship-system/config/application-prod.yml`,修改以下配置:

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://your-db-host:3306/college_internship_system
    username: internship_user
    password: your_secure_password

# Redis 配置
  data:
    redis:
      host: your-redis-host
      port: 6379
      password: your_redis_password

# 阿里云 OSS 配置
aliyun:
  oss:
    endpoint: your-oss-endpoint
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: your-bucket-name

# JWT 配置
jwt:
  secret: your-jwt-secret-key-change-this-in-production
```

#### 4. 创建系统服务 (Linux)

创建 systemd 服务文件 `/etc/systemd/system/internship-system.service`:

```ini
[Unit]
Description=College Internship Management System
After=syslog.target network.target mysql.service redis.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/internship-system
ExecStart=/usr/bin/java -jar -Xms2g -Xmx4g -Dspring.profiles.active=prod -Dspring.config.location=/opt/internship-system/config/application-prod.yml /opt/internship-system/app.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=10
StandardOutput=append:/opt/internship-system/logs/application.log
StandardError=append:/opt/internship-system/logs/error.log

[Install]
WantedBy=multi-user.target
```

启用并启动服务:

```bash
# 重新加载 systemd
sudo systemctl daemon-reload

# 启用服务(开机自启)
sudo systemctl enable internship-system

# 启动服务
sudo systemctl start internship-system

# 查看状态
sudo systemctl status internship-system
```

### 方式二: Docker 部署

#### 1. 创建 Dockerfile

项目根目录下的 `deployment/Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/college-internship-management-system-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
```

#### 2. 构建 Docker 镜像

```bash
# 构建应用
mvn clean package -DskipTests

# 构建 Docker 镜像
docker build -t internship-system:latest -f deployment/Dockerfile .
```

#### 3. 使用 Docker Compose 部署

创建 `deployment/docker-compose.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: internship-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root_password
      MYSQL_DATABASE: college_internship_system
      MYSQL_USER: internship_user
      MYSQL_PASSWORD: user_password
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ../src/main/resources/sql:/docker-entrypoint-initdb.d
    networks:
      - internship-network

  redis:
    image: redis:7-alpine
    container_name: internship-redis
    command: redis-server --requirepass redis_password
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    networks:
      - internship-network

  app:
    image: internship-system:latest
    container_name: internship-app
    depends_on:
      - mysql
      - redis
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/college_internship_system
      SPRING_DATASOURCE_USERNAME: internship_user
      SPRING_DATASOURCE_PASSWORD: user_password
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PASSWORD: redis_password
    networks:
      - internship-network
    restart: unless-stopped

volumes:
  mysql-data:
  redis-data:

networks:
  internship-network:
    driver: bridge
```

启动服务:

```bash
cd deployment
docker-compose up -d
```

## 配置说明

### 核心配置项

| 配置项 | 说明 | 默认值 | 生产建议 |
|--------|------|--------|----------|
| server.port | 服务端口 | 8080 | 8080 或 80/443 |
| spring.datasource.url | 数据库连接 | localhost:3306 | 实际数据库地址 |
| spring.datasource.hikari.maximum-pool-size | 数据库连接池大小 | 20 | 根据并发调整 |
| spring.data.redis.host | Redis 地址 | localhost | 实际 Redis 地址 |
| jwt.secret | JWT 密钥 | 默认密钥 | **必须修改** |
| jwt.expiration | Token 有效期 | 24小时 | 根据需求调整 |
| aliyun.oss.* | OSS 配置 | - | **必须配置** |

### 安全配置建议

1. **修改默认密码**: 所有默认密码必须修改
2. **JWT 密钥**: 使用强随机密钥,至少 32 字符
3. **数据库密码**: 使用强密码,定期更换
4. **Redis 密码**: 启用密码认证
5. **OSS 密钥**: 妥善保管,不要提交到代码仓库

### 性能优化配置

```yaml
# JVM 参数建议
-Xms2g -Xmx4g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=/opt/internship-system/logs/

# 数据库连接池
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

# Redis 连接池
  data:
    redis:
      lettuce:
        pool:
          max-active: 20
          max-idle: 10
          min-idle: 5
```

## 启动与停止

### Systemd 服务方式

```bash
# 启动服务
sudo systemctl start internship-system

# 停止服务
sudo systemctl stop internship-system

# 重启服务
sudo systemctl restart internship-system

# 查看状态
sudo systemctl status internship-system

# 查看日志
sudo journalctl -u internship-system -f
```

### Docker Compose 方式

```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 重启服务
docker-compose restart

# 查看日志
docker-compose logs -f app
```

### 手动启动方式

```bash
# 前台启动
java -jar -Dspring.profiles.active=prod /opt/internship-system/app.jar

# 后台启动
nohup java -jar -Dspring.profiles.active=prod /opt/internship-system/app.jar > /opt/internship-system/logs/application.log 2>&1 &

# 查看进程
ps aux | grep internship

# 停止进程
kill -15 <PID>
```

## 健康检查

### 1. 应用健康检查

```bash
# 检查应用是否启动
curl http://localhost:8080/api/v1/actuator/health

# 检查 API 是否正常
curl http://localhost:8080/api/v1/dictionary/colleges
```

### 2. 数据库连接检查

```bash
# 登录数据库
mysql -u internship_user -p college_internship_system

# 检查连接数
SHOW PROCESSLIST;

# 检查表状态
SHOW TABLE STATUS;
```

### 3. Redis 连接检查

```bash
# 连接 Redis
redis-cli -h localhost -p 6379 -a your_password

# 检查连接
PING

# 查看键
KEYS *

# 查看内存使用
INFO memory
```

### 4. 日志检查

```bash
# 查看应用日志
tail -f /opt/internship-system/logs/application.log

# 查看错误日志
tail -f /opt/internship-system/logs/error.log

# 搜索错误
grep -i error /opt/internship-system/logs/application.log
```

## 故障排查

### 常见问题

#### 1. 应用无法启动

**症状**: 服务启动失败或立即退出

**排查步骤**:
```bash
# 查看日志
sudo journalctl -u internship-system -n 100

# 检查端口占用
sudo netstat -tulpn | grep 8080

# 检查 Java 版本
java -version

# 手动启动查看详细错误
java -jar /opt/internship-system/app.jar
```

**常见原因**:
- 端口被占用
- Java 版本不匹配
- 配置文件错误
- 数据库连接失败

#### 2. 数据库连接失败

**症状**: 日志显示 "Could not get JDBC Connection"

**排查步骤**:
```bash
# 检查 MySQL 服务
sudo systemctl status mysql

# 测试数据库连接
mysql -h localhost -u internship_user -p college_internship_system

# 检查防火墙
sudo ufw status
sudo firewall-cmd --list-all
```

**解决方案**:
- 确认数据库服务运行正常
- 检查用户名密码是否正确
- 确认数据库地址和端口
- 检查防火墙规则

#### 3. Redis 连接失败

**症状**: 日志显示 "Unable to connect to Redis"

**排查步骤**:
```bash
# 检查 Redis 服务
sudo systemctl status redis

# 测试 Redis 连接
redis-cli -h localhost -p 6379 -a your_password ping

# 检查 Redis 配置
cat /etc/redis/redis.conf | grep bind
```

**解决方案**:
- 确认 Redis 服务运行正常
- 检查密码配置
- 确认 bind 地址配置
- 检查防火墙规则

#### 4. 文件上传失败

**症状**: 文件上传返回错误

**排查步骤**:
- 检查 OSS 配置是否正确
- 验证 AccessKey 和 SecretKey
- 确认 Bucket 存在且有权限
- 检查网络连接

#### 5. 内存溢出

**症状**: 应用崩溃,日志显示 OutOfMemoryError

**解决方案**:
```bash
# 增加 JVM 内存
# 修改 systemd 服务文件或启动脚本
-Xms4g -Xmx8g

# 分析堆转储文件
jmap -dump:format=b,file=heap.bin <PID>
```

### 性能问题排查

#### 1. 响应慢

```bash
# 检查 CPU 使用率
top
htop

# 检查内存使用
free -h

# 检查磁盘 IO
iostat -x 1

# 检查数据库慢查询
mysql> SHOW FULL PROCESSLIST;
mysql> SELECT * FROM mysql.slow_log;
```

#### 2. 数据库连接池耗尽

```bash
# 查看当前连接数
mysql> SHOW STATUS LIKE 'Threads_connected';

# 查看最大连接数
mysql> SHOW VARIABLES LIKE 'max_connections';

# 增加连接池大小
# 修改 application-prod.yml
spring.datasource.hikari.maximum-pool-size: 100
```

## 备份与恢复

### 数据库备份

```bash
# 完整备份
mysqldump -u root -p college_internship_system > backup_$(date +%Y%m%d_%H%M%S).sql

# 仅备份结构
mysqldump -u root -p --no-data college_internship_system > schema_backup.sql

# 仅备份数据
mysqldump -u root -p --no-create-info college_internship_system > data_backup.sql

# 定时备份 (添加到 crontab)
0 2 * * * /usr/bin/mysqldump -u root -pYourPassword college_internship_system > /backup/db_$(date +\%Y\%m\%d).sql
```

### 数据库恢复

```bash
# 恢复数据库
mysql -u root -p college_internship_system < backup_20240101_020000.sql

# 恢复到新数据库
mysql -u root -p -e "CREATE DATABASE college_internship_system_restore"
mysql -u root -p college_internship_system_restore < backup_20240101_020000.sql
```

### Redis 备份

```bash
# Redis 自动持久化 (RDB)
# 配置 redis.conf
save 900 1
save 300 10
save 60 10000

# 手动触发保存
redis-cli -a your_password SAVE

# 备份 RDB 文件
cp /var/lib/redis/dump.rdb /backup/redis_$(date +%Y%m%d).rdb
```

## 监控建议

### 应用监控

- 使用 Spring Boot Actuator 暴露监控端点
- 集成 Prometheus + Grafana 进行监控
- 配置告警规则

### 日志监控

- 使用 ELK (Elasticsearch + Logstash + Kibana) 收集日志
- 配置日志级别和滚动策略
- 设置关键错误告警

### 性能监控

- 监控 JVM 内存使用
- 监控数据库连接池
- 监控 API 响应时间
- 监控系统资源使用

## 安全加固

### 1. 网络安全

```bash
# 配置防火墙 (UFW - Ubuntu)
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable

# 配置防火墙 (firewalld - CentOS)
sudo firewall-cmd --permanent --add-service=ssh
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --reload
```

### 2. 应用安全

- 使用 HTTPS (配置 SSL 证书)
- 启用 CORS 限制
- 配置请求频率限制
- 定期更新依赖包

### 3. 数据库安全

- 禁用 root 远程登录
- 使用专用数据库用户
- 定期备份数据
- 启用审计日志

## 升级指南

### 应用升级

```bash
# 1. 备份当前版本
cp /opt/internship-system/app.jar /opt/internship-system/app.jar.backup

# 2. 停止服务
sudo systemctl stop internship-system

# 3. 部署新版本
sudo cp target/college-internship-management-system-0.0.2-SNAPSHOT.jar /opt/internship-system/app.jar

# 4. 执行数据库迁移 (如有)
mysql -u root -p college_internship_system < migration/v0.0.2.sql

# 5. 启动服务
sudo systemctl start internship-system

# 6. 验证
curl http://localhost:8080/api/v1/actuator/health
```

### 回滚

```bash
# 1. 停止服务
sudo systemctl stop internship-system

# 2. 恢复旧版本
sudo cp /opt/internship-system/app.jar.backup /opt/internship-system/app.jar

# 3. 恢复数据库 (如需要)
mysql -u root -p college_internship_system < backup/db_before_upgrade.sql

# 4. 启动服务
sudo systemctl start internship-system
```

## 联系支持

如遇到部署问题,请联系技术支持:
- 邮箱: support@university.edu.cn
- 文档: 查看项目 docs 目录下的其他文档
- 日志: 提供完整的错误日志以便快速定位问题
