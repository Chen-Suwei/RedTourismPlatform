# ============================================
# Dockerfile - 星火之旅 (YOUR_DOMAIN) 后端
# ============================================
# 构建阶段：使用 Maven + JDK 21 编译打包
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# 先复制 pom.xml 并下载依赖（利用 Docker 缓存层）
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# 复制源码并打包
COPY src ./src
RUN mvn clean package -DskipTests -B

# ============================================
# 运行阶段：使用轻量 JRE 21 镜像
FROM eclipse-temurin:21-jre
WORKDIR /app

# 从构建阶段复制打包好的 JAR
COPY --from=build /build/target/*.jar app.jar

# 创建文件上传目录
RUN mkdir -p /app/files

# 暴露后端端口
EXPOSE 9090

# 使用 Docker 专用配置启动
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
