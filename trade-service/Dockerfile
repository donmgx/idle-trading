# 1. 基础镜像：使用 Eclipse Temurin JDK 11 (Alpine Linux 版，体积小且安全)
FROM eclipse-temurin:11-jre-alpine

# 2. 维护者信息
LABEL maintainer="YuanYufan <yufanyuan70@gmail.com>"

# 3. 安装时区数据并设置时区，手动安装
RUN apk add --no-cache tzdata && \
    ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

# 4. 拷贝 jar 包
COPY target/trade-service.jar app.jar

# 5. 暴露端口
EXPOSE 8085

# 6. 定义环境变量

ENV NACOS_ADDR="nacos:8848"

# 7. 启动命令
# 使用 ["sh", "-c", "..."] 确保变量能被解析
ENTRYPOINT ["sh", "-c", "java -jar app.jar --spring.cloud.nacos.discovery.server-addr=${NACOS_ADDR} --spring.cloud.nacos.config.server-addr=${NACOS_ADDR}"]