# =============================================
# 高校实习管理系统 Docker 镜像
# =============================================

# 使用 OpenJDK 17 作为基础镜像
FROM openjdk:17-jdk-slim

# 设置维护者信息
LABEL maintainer="university-dev-team@university.edu.cn"
LABEL description="College Internship Management System Backend"
LABEL version="1.0.0"

# 设置工作目录
WORKDIR /app

# 创建日志目录
RUN mkdir -p /app/logs

# 复制 JAR 包到容器
COPY target/college-internship-management-system-*.jar /app/app.jar

# 暴露端口
EXPOSE 8080

# 设置 JVM 参数
ENV JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/api/v1/actuator/health || exit 1

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dspring.profiles.active=prod -jar /app/app.jar"]
