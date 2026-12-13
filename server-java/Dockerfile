# ---------- 阶段 1：构建 ----------
FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /app

# Maven 用户级配置：把中央仓库换成阿里云镜像，加快国内网络下的依赖下载。
# Maven 默认读取 /root/.m2/settings.xml（镜像内以 root 用户运行）。
COPY maven-settings.xml /root/.m2/settings.xml

# 先只拷依赖清单，利用 Docker 层缓存。
# --mount=type=cache 让 /root/.m2/repository 在多次构建之间复用，改源码时不必重新下载依赖；
# 需要 BuildKit（Docker Desktop 默认开启）。
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2/repository \
    mvn -B -q dependency:go-offline

# 再拷源码（.dockerignore 已排除 target / IDE 文件）
COPY src ./src

# 跳过测试，产出可执行 jar（clean 避免残留旧配置）
RUN --mount=type=cache,target=/root/.m2/repository \
    mvn -B clean package -DskipTests

# ---------- 阶段 2：运行 ----------
FROM eclipse-temurin:25-jre

WORKDIR /app

ENV TZ=Asia/Shanghai
# 容器默认使用生产配置，数据库与 JWT 密钥由运行时环境变量提供
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

# Spring Boot 可执行 jar（target 下另一个 .original 不会被匹配）
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 3000

# 使用 exec 让 java 成为容器 1 号进程，便于 docker stop 时优雅停机
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
