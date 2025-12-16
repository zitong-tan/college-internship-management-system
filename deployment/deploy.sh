#!/bin/bash

# =============================================
# 高校实习管理系统部署脚本
# 用途: 自动化部署应用到服务器
# 使用: ./deploy.sh [environment]
# 示例: ./deploy.sh prod
# =============================================

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 配置变量
APP_NAME="college-internship-management-system"
DEPLOY_DIR="/opt/internship-system"
CONFIG_DIR="${DEPLOY_DIR}/config"
LOGS_DIR="${DEPLOY_DIR}/logs"
BACKUP_DIR="${DEPLOY_DIR}/backup"
JAR_NAME="app.jar"

# 环境参数
ENVIRONMENT=${1:-prod}

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}高校实习管理系统部署脚本${NC}"
echo -e "${GREEN}========================================${NC}"
echo -e "部署环境: ${YELLOW}${ENVIRONMENT}${NC}"
echo -e "部署目录: ${YELLOW}${DEPLOY_DIR}${NC}"
echo ""

# 检查是否为 root 用户
if [ "$EUID" -ne 0 ]; then 
  echo -e "${RED}错误: 请使用 root 用户或 sudo 运行此脚本${NC}"
  exit 1
fi

# 检查 Java 是否安装
echo -e "${YELLOW}[1/10] 检查 Java 环境...${NC}"
if ! command -v java &> /dev/null; then
    echo -e "${RED}错误: 未检测到 Java,请先安装 JDK 17${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo -e "${RED}错误: Java 版本过低,需要 JDK 17 或更高版本${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Java 环境检查通过${NC}"

# 检查 JAR 包是否存在
echo -e "${YELLOW}[2/10] 检查 JAR 包...${NC}"
if [ ! -f "../target/${APP_NAME}-0.0.1-SNAPSHOT.jar" ]; then
    echo -e "${RED}错误: JAR 包不存在,请先执行 mvn clean package${NC}"
    exit 1
fi
echo -e "${GREEN}✓ JAR 包检查通过${NC}"

# 创建部署目录
echo -e "${YELLOW}[3/10] 创建部署目录...${NC}"
mkdir -p ${DEPLOY_DIR}
mkdir -p ${CONFIG_DIR}
mkdir -p ${LOGS_DIR}
mkdir -p ${BACKUP_DIR}
echo -e "${GREEN}✓ 部署目录创建完成${NC}"

# 停止现有服务
echo -e "${YELLOW}[4/10] 停止现有服务...${NC}"
if systemctl is-active --quiet internship-system; then
    echo "正在停止服务..."
    systemctl stop internship-system
    echo -e "${GREEN}✓ 服务已停止${NC}"
else
    echo "服务未运行,跳过停止步骤"
fi

# 备份旧版本
echo -e "${YELLOW}[5/10] 备份旧版本...${NC}"
if [ -f "${DEPLOY_DIR}/${JAR_NAME}" ]; then
    BACKUP_FILE="${BACKUP_DIR}/${JAR_NAME}.$(date +%Y%m%d_%H%M%S).backup"
    cp ${DEPLOY_DIR}/${JAR_NAME} ${BACKUP_FILE}
    echo -e "${GREEN}✓ 旧版本已备份到: ${BACKUP_FILE}${NC}"
else
    echo "未发现旧版本,跳过备份"
fi

# 复制新版本
echo -e "${YELLOW}[6/10] 部署新版本...${NC}"
cp ../target/${APP_NAME}-0.0.1-SNAPSHOT.jar ${DEPLOY_DIR}/${JAR_NAME}
echo -e "${GREEN}✓ 新版本部署完成${NC}"

# 复制配置文件
echo -e "${YELLOW}[7/10] 复制配置文件...${NC}"
if [ ! -f "${CONFIG_DIR}/application-${ENVIRONMENT}.yml" ]; then
    cp application-${ENVIRONMENT}.yml ${CONFIG_DIR}/
    echo -e "${YELLOW}⚠ 请修改配置文件: ${CONFIG_DIR}/application-${ENVIRONMENT}.yml${NC}"
else
    echo "配置文件已存在,跳过复制"
fi
echo -e "${GREEN}✓ 配置文件处理完成${NC}"

# 安装 systemd 服务
echo -e "${YELLOW}[8/10] 安装 systemd 服务...${NC}"
if [ ! -f "/etc/systemd/system/internship-system.service" ]; then
    cp internship-system.service /etc/systemd/system/
    systemctl daemon-reload
    systemctl enable internship-system
    echo -e "${GREEN}✓ systemd 服务安装完成${NC}"
else
    echo "systemd 服务已存在,跳过安装"
fi

# 启动服务
echo -e "${YELLOW}[9/10] 启动服务...${NC}"
systemctl start internship-system
sleep 5

# 检查服务状态
echo -e "${YELLOW}[10/10] 检查服务状态...${NC}"
if systemctl is-active --quiet internship-system; then
    echo -e "${GREEN}✓ 服务启动成功${NC}"
    systemctl status internship-system --no-pager
else
    echo -e "${RED}✗ 服务启动失败,请查看日志:${NC}"
    echo "  journalctl -u internship-system -n 50"
    echo "  tail -f ${LOGS_DIR}/application.log"
    exit 1
fi

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}部署完成!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "服务管理命令:"
echo "  启动服务: systemctl start internship-system"
echo "  停止服务: systemctl stop internship-system"
echo "  重启服务: systemctl restart internship-system"
echo "  查看状态: systemctl status internship-system"
echo "  查看日志: journalctl -u internship-system -f"
echo ""
echo "应用访问地址:"
echo "  http://localhost:8080/api/v1"
echo ""
echo "健康检查:"
echo "  curl http://localhost:8080/api/v1/actuator/health"
echo ""
