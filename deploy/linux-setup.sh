#!/bin/bash

# 显示彩色输出
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}===== AFD项目服务器初始化脚本 =====${NC}"

# 检查是否以root运行
if [ "$(id -u)" != "0" ]; then
   echo -e "${RED}此脚本必须以root用户运行${NC}" 
   exit 1
fi

# 创建工作目录
echo -e "${GREEN}创建工作目录...${NC}"
mkdir -p /root/afd-deploy
cd /root/afd-deploy

# 安装必要的软件
echo -e "${GREEN}安装必要的软件...${NC}"
apt-get update
apt-get install -y git curl unzip

# 安装Docker
echo -e "${GREEN}安装Docker...${NC}"
if ! command -v docker &> /dev/null; then
    curl -fsSL https://get.docker.com | sh
else
    echo -e "${YELLOW}Docker已安装，跳过...${NC}"
fi

# 安装Docker Compose
echo -e "${GREEN}安装Docker Compose...${NC}"
if ! command -v docker-compose &> /dev/null; then
    curl -L "https://github.com/docker/compose/releases/download/v2.24.6/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
else
    echo -e "${YELLOW}Docker Compose已安装，跳过...${NC}"
fi

# 创建必要的目录
echo -e "${GREEN}创建必要的目录...${NC}"
mkdir -p /root/afd-deploy/upload
mkdir -p /root/afd-deploy/nginx/conf.d

echo -e "${GREEN}===== 服务器初始化完成 =====${NC}"
echo -e "${YELLOW}下一步: 上传项目文件到 /root/afd-deploy/ 目录${NC}" 