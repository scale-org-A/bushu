FROM openjdk:17-jdk-slim

WORKDIR /app

# 复制Maven包
COPY ./target/afd-0.0.1-SNAPSHOT.jar app.jar

# 创建上传文件目录
RUN mkdir -p /app/upload/files

# 设置环境变量
ENV SPRING_PROFILES_ACTIVE=prod

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"] 