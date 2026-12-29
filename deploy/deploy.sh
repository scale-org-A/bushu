#!/bin/bash

# 部署脚本 - AFD项目Docker部署

# 显示彩色输出
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}===== AFD项目部署脚本 =====${NC}"

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker未安装，请先安装Docker${NC}"
    echo "可以通过以下命令安装Docker:"
    echo "curl -fsSL https://get.docker.com | sh"
    exit 1
fi

# 检查docker-compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo -e "${YELLOW}警告: Docker Compose未安装，正在安装...${NC}"
    curl -L "https://github.com/docker/compose/releases/download/v2.24.6/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
    echo -e "${GREEN}Docker Compose安装完成${NC}"
fi

# 创建必要的目录
echo -e "${GREEN}创建必要的目录...${NC}"
mkdir -p upload
mkdir -p nginx/conf.d

# 检查配置文件是否存在
if [ ! -f "docker-compose.yml" ]; then
    echo -e "${RED}错误: docker-compose.yml不存在${NC}"
    exit 1
fi

if [ ! -f "nginx/conf.d/default.conf" ]; then
    echo -e "${RED}错误: nginx配置文件不存在${NC}"
    exit 1
fi

# 打包应用
echo -e "${GREEN}打包Spring Boot应用...${NC}"
./mvnw clean package -DskipTests

# 构建并启动容器
echo -e "${GREEN}构建并启动Docker容器...${NC}"
docker-compose up -d --build

# 检查容器状态
echo -e "${GREEN}检查容器状态...${NC}"
docker-compose ps

echo -e "${GREEN}===== 部署完成 =====${NC}"
echo -e "应用访问地址: ${YELLOW}http://服务器IP${NC}"
echo -e "静态文件访问地址: ${YELLOW}http://服务器IP/files/...${NC}"
echo -e "${YELLOW}注意: 请确保在docker-compose.yml中设置了正确的数据库密码和阿里云OSS配置${NC}" 