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

确保服务器已安装Docker和Docker Compose。如果没有安装，可以使用以下命令安装：

```bash
# 安装Docker
curl -fsSL https://get.docker.com | sh

# 安装Docker Compose
curl -L "https://github.com/docker/compose/releases/download/v2.24.6/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
chmod +x /usr/local/bin/docker-compose
```

### 2. 项目文件准备

将项目文件上传到服务器，包括：

- Dockerfile
- docker-compose.yml
- nginx/conf.d/default.conf
- deploy.sh
- src/main/resources/application-prod.yml

### 3. 配置修改

编辑`docker-compose.yml`文件，修改以下配置：

- MySQL密码：修改`MYSQL_ROOT_PASSWORD`、`SPRING_DATASOURCE_PASSWORD`
- 阿里云OSS配置（如果需要）：修改`OSS_ACCESS_KEY_ID`和`OSS_ACCESS_KEY_SECRET`

### 4. 执行部署脚本

```bash
# 添加执行权限
chmod +x deploy.sh

# 执行部署脚本
./deploy.sh
```

### 5. 验证部署

部署完成后，可以通过以下URL访问应用：

- 应用访问地址：`http://服务器IP`
- 静态文件访问地址：`http://服务器IP/files/...`

## 数据库迁移

如需从本地数据库迁移数据到服务器：

```bash
# 在本地导出数据
mysqldump -u root -p afd > afd_backup.sql

# 将备份文件上传到服务器

# 在服务器上导入数据
docker exec -i afd-mysql mysql -uroot -pyour_mysql_password afd < afd_backup.sql
```

## 文件迁移

如需迁移本地上传的文件：

```bash
# 将本地文件目录上传到服务器的upload目录
scp -r /本地路径/upload/* 用户名@服务器IP:/项目路径/upload/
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