# 部署文件说明

本目录包含高校实习管理系统的部署相关文件和脚本。

## 文件列表

### 配置文件
- `application-prod.yml` - 生产环境配置文件
- `internship-system.service` - Systemd 服务配置文件

### 数据库脚本
- `init-database.sql` - 数据库完整初始化脚本(包含表结构和基础数据)
- `test-data.sql` - 测试数据导入脚本(仅用于开发/测试环境)

### Docker 部署
- `Dockerfile` - Docker 镜像构建文件
- `docker-compose.yml` - Docker Compose 编排文件

### 部署脚本
- `deploy.sh` - 自动化部署脚本(Linux)

## 快速开始

### 方式一: 传统部署 (推荐用于生产环境)

1. **准备环境**
   ```bash
   # 安装 Java 17
   sudo apt install openjdk-17-jdk -y
   
   # 安装 MySQL 8.0
   sudo apt install mysql-server -y
   
   # 安装 Redis 7.0
   sudo apt install redis-server -y
   ```

2. **初始化数据库**
   ```bash
   # 执行数据库初始化脚本
   mysql -u root -p < init-database.sql
   ```

3. **配置应用**
   ```bash
   # 复制并修改配置文件
   cp application-prod.yml /opt/internship-system/config/
   
   # 编辑配置文件,修改数据库、Redis、OSS 等配置
   vim /opt/internship-system/config/application-prod.yml
   ```

4. **构建应用**
   ```bash
   # 返回项目根目录
   cd ..
   
   # 使用 Maven 构建
   mvn clean package -DskipTests
   ```

5. **部署应用**
   ```bash
   # 返回 deployment 目录
   cd deployment
   
   # 执行部署脚本
   sudo chmod +x deploy.sh
   sudo ./deploy.sh prod
   ```

6. **验证部署**
   ```bash
   # 检查服务状态
   systemctl status internship-system
   
   # 测试健康检查
   curl http://localhost:8080/api/v1/actuator/health
   ```

### 方式二: Docker 部署

1. **构建应用**
   ```bash
   # 返回项目根目录
   cd ..
   
   # 使用 Maven 构建
   mvn clean package -DskipTests
   ```

2. **修改配置**
   ```bash
   # 编辑 docker-compose.yml,修改密码和 OSS 配置
   vim deployment/docker-compose.yml
   ```

3. **启动服务**
   ```bash
   # 进入 deployment 目录
   cd deployment
   
   # 使用 Docker Compose 启动
   docker-compose up -d
   ```

4. **查看日志**
   ```bash
   # 查看应用日志
   docker-compose logs -f app
   
   # 查看所有服务日志
   docker-compose logs -f
   ```

5. **验证部署**
   ```bash
   # 检查容器状态
   docker-compose ps
   
   # 测试健康检查
   curl http://localhost:8080/api/v1/actuator/health
   ```

## 配置说明

### 必须修改的配置项

在 `application-prod.yml` 中,以下配置项必须修改:

1. **数据库配置**
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://your-db-host:3306/college_internship_system
       username: internship_user
       password: your_secure_password_change_this
   ```

2. **Redis 配置**
   ```yaml
   spring:
     data:
       redis:
         host: your-redis-host
         password: your_redis_password_change_this
   ```

3. **JWT 密钥** (非常重要!)
   ```yaml
   jwt:
     secret: CHANGE_THIS_TO_A_STRONG_RANDOM_SECRET_KEY_IN_PRODUCTION
   ```

4. **阿里云 OSS 配置**
   ```yaml
   aliyun:
     oss:
       access-key-id: your_access_key_id_change_this
       access-key-secret: your_access_key_secret_change_this
       bucket-name: your_bucket_name_change_this
   ```

## 数据库管理

### 初始化数据库
```bash
# 完整初始化(包含表结构和基础数据)
mysql -u root -p < init-database.sql
```

### 导入测试数据(仅开发/测试环境)
```bash
# 导入测试用户和测试数据
mysql -u root -p college_internship_system < test-data.sql
```

### 备份数据库
```bash
# 完整备份
mysqldump -u root -p college_internship_system > backup_$(date +%Y%m%d_%H%M%S).sql

# 仅备份数据
mysqldump -u root -p --no-create-info college_internship_system > data_backup.sql
```

### 恢复数据库
```bash
# 恢复数据库
mysql -u root -p college_internship_system < backup_20240101_020000.sql
```

## 服务管理

### Systemd 服务管理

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

# 开机自启
sudo systemctl enable internship-system

# 禁用自启
sudo systemctl disable internship-system
```

### Docker 服务管理

```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose down

# 重启服务
docker-compose restart

# 查看日志
docker-compose logs -f app

# 查看容器状态
docker-compose ps

# 进入容器
docker-compose exec app bash
```

## 日志查看

### Systemd 部署日志

```bash
# 应用日志
tail -f /opt/internship-system/logs/application.log

# 错误日志
tail -f /opt/internship-system/logs/error.log

# Systemd 日志
journalctl -u internship-system -f
```

### Docker 部署日志

```bash
# 应用日志
docker-compose logs -f app

# MySQL 日志
docker-compose logs -f mysql

# Redis 日志
docker-compose logs -f redis
```

## 健康检查

```bash
# 检查应用健康状态
curl http://localhost:8080/api/v1/actuator/health

# 检查数据库连接
mysql -h localhost -u internship_user -p college_internship_system -e "SELECT 1"

# 检查 Redis 连接
redis-cli -h localhost -p 6379 -a your_password ping
```

## 故障排查

### 应用无法启动

1. 检查 Java 版本
   ```bash
   java -version
   ```

2. 检查端口占用
   ```bash
   sudo netstat -tulpn | grep 8080
   ```

3. 查看详细日志
   ```bash
   journalctl -u internship-system -n 100
   ```

### 数据库连接失败

1. 检查 MySQL 服务
   ```bash
   sudo systemctl status mysql
   ```

2. 测试数据库连接
   ```bash
   mysql -h localhost -u internship_user -p college_internship_system
   ```

3. 检查防火墙
   ```bash
   sudo ufw status
   ```

### Redis 连接失败

1. 检查 Redis 服务
   ```bash
   sudo systemctl status redis
   ```

2. 测试 Redis 连接
   ```bash
   redis-cli -h localhost -p 6379 -a your_password ping
   ```

## 安全建议

1. **修改默认密码**: 所有默认密码必须修改
2. **使用强密码**: 数据库、Redis、JWT 密钥使用强密码
3. **配置防火墙**: 仅开放必要端口
4. **定期备份**: 配置自动备份任务
5. **更新依赖**: 定期更新系统和依赖包
6. **监控日志**: 配置日志监控和告警

## 性能优化

1. **JVM 参数调优**
   ```bash
   -Xms4g -Xmx8g
   -XX:+UseG1GC
   -XX:MaxGCPauseMillis=200
   ```

2. **数据库连接池**
   ```yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 50
         minimum-idle: 10
   ```

3. **Redis 连接池**
   ```yaml
   spring:
     data:
       redis:
         lettuce:
           pool:
             max-active: 20
             max-idle: 10
   ```

## 更多信息

详细的部署指南请参考: `docs/deployment-guide.md`

## 技术支持

如遇到问题,请联系:
- 邮箱: support@university.edu.cn
- 提供完整的错误日志以便快速定位问题
