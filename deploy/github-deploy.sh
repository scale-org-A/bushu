#!/bin/bash

# GitHub自动部署脚本 - AFD项目

# 显示彩色输出
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}===== AFD项目GitHub自动部署脚本 =====${NC}"

# 检查参数
if [ "$#" -lt 1 ]; then
    echo -e "${RED}错误: 缺少GitHub仓库URL${NC}"
    echo "用法: $0 <GitHub仓库URL> [分支名称]"
    echo "示例: $0 https://github.com/username/afd.git main"
    exit 1
fi

# 设置变量
REPO_URL=$1
BRANCH=${2:-main}  # 如果没有提供分支名称，默认使用main
WORK_DIR="/root/afd-deploy"

echo -e "${GREEN}仓库: ${REPO_URL}${NC}"
echo -e "${GREEN}分支: ${BRANCH}${NC}"
echo -e "${GREEN}工作目录: ${WORK_DIR}${NC}"

# 创建工作目录
mkdir -p $WORK_DIR
cd $WORK_DIR

# 检查是否已经克隆过仓库
if [ -d ".git" ]; then
    echo -e "${GREEN}更新代码...${NC}"
    git pull origin $BRANCH
else
    echo -e "${GREEN}克隆代码...${NC}"
    git clone --branch $BRANCH $REPO_URL .
fi

# 检查deploy目录是否存在
if [ ! -d "deploy" ]; then
    echo -e "${RED}错误: deploy目录不存在${NC}"
    exit 1
fi

# 复制部署文件到工作目录
echo -e "${GREEN}准备部署文件...${NC}"
cp -r deploy/* $WORK_DIR/
cp -r deploy/.* $WORK_DIR/ 2>/dev/null || true

# 执行Maven打包
echo -e "${GREEN}执行Maven打包...${NC}"
./mvnw clean package -DskipTests

# 检查打包结果
if [ ! -f "target/afd-0.0.1-SNAPSHOT.jar" ]; then
    echo -e "${RED}错误: 打包失败，找不到JAR文件${NC}"
    exit 1
fi

# 复制JAR文件到deploy目录
echo -e "${GREEN}复制JAR文件到部署目录...${NC}"
cp target/afd-0.0.1-SNAPSHOT.jar $WORK_DIR/

# 执行部署脚本
echo -e "${GREEN}执行部署脚本...${NC}"
chmod +x deploy.sh
./deploy.sh

echo -e "${GREEN}===== GitHub部署完成 =====${NC}"
echo -e "应用访问地址: ${YELLOW}http://服务器IP${NC}" 