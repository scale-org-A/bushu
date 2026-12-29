# AFD项目部署指南

本文档提供了使用Docker部署AFD项目的详细步骤。

## 系统要求

- Linux服务器 (推荐Ubuntu 20.04或更高版本)
- Docker
- Docker Compose
- 至少2GB内存
- 至少20GB磁盘空间

## 部署步骤

### 1. 准备服务器环境

首先在服务器上运行初始化脚本:

```bash
# 添加执行权限
chmod +x linux-setup.sh

# 执行初始化脚本
./linux-setup.sh
```

这个脚本会自动安装Docker和Docker Compose。

### 2. 项目文件准备

将项目文件上传到服务器的`/root/afd-deploy`目录，包括：

- Dockerfile
- docker-compose.yml
- nginx/conf.d/default.conf
- deploy.sh
- application-prod.yml

你可以使用以下命令解压部署文件：

```bash
# 解压部署文件
unzip afd-deploy.zip -d /root/afd-deploy
```

### 3. 执行部署脚本

```bash
# 进入部署目录
cd /root/afd-deploy

# 添加执行权限
chmod +x deploy.sh

# 执行部署脚本
./deploy.sh
```

### 4. 验证部署

部署完成后，可以通过以下URL访问应用：

- 应用访问地址：`http://服务器IP`
- 静态文件访问地址：`http://服务器IP/files/...`

## 使用GitHub自动部署

如果你想使用GitHub自动部署，可以按照以下步骤操作：

```bash
# 添加执行权限
chmod +x github-deploy.sh

# 执行GitHub部署脚本
./github-deploy.sh https://github.com/你的用户名/afd.git main
```

## 数据库迁移

如需从本地数据库迁移数据到服务器：

```bash
# 在本地导出数据
mysqldump -u root -p afd > afd_backup.sql

# 将备份文件上传到服务器

# 在服务器上导入数据
docker exec -i afd-mysql mysql -uroot -p1234 afd < afd_backup.sql
```

## 文件迁移

如需迁移本地上传的文件：

```bash
# 将本地文件目录上传到服务器的upload目录
scp -r /本地路径/upload/* root@服务器IP:/root/afd-deploy/upload/
```

## 常见问题

### 1. 容器无法启动

检查日志：

```bash
docker-compose logs app
```

### 2. 静态文件无法访问

确保文件权限正确：

```bash
chmod -R 755 upload/
```

### 3. 数据库连接失败

检查MySQL容器是否正常运行：

```bash
docker-compose ps mysql
```

## 维护命令

- 重启应用：`docker-compose restart app`
- 查看日志：`docker-compose logs -f app`
- 停止所有服务：`docker-compose down`
- 启动所有服务：`docker-compose up -d` 