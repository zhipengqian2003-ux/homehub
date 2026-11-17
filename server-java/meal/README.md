# meal 后端（Spring Boot + MyBatis）

由原 Node.js / Express 后端（`../server`）重构而来。接口路径、请求/响应字段、HTTP 状态码、JWT 载荷与 bcrypt 密码哈希均保持兼容，前端（`../client`）无需修改。

## 技术栈

| 组件 | 版本/说明 |
| --- | --- |
| Java | 25 |
| Spring Boot | 4.0.9（`spring-boot-starter-webmvc`） |
| MyBatis | `mybatis-spring-boot-starter` 4.0.1，注解 + XML 混用 |
| MySQL | 8.x，`mysql-connector-j` |
| JWT | `com.auth0:java-jwt` 4.4.0，HS256，与 Node 的 `jsonwebtoken` 互通 |
| 密码 | `spring-security-crypto` 的 `BCryptPasswordEncoder`，兼容 `$2a$` / `$2b$` 哈希 |

## 分层结构

```
com.qianzhipeng.meal
├── controller    # 接口层：路由、参数接收、按原 Node 行为返回状态码
├── service       # 业务层：参数校验、业务规则、抽奖随机逻辑
├── mapper        # 持久层：简单 CRUD 用注解，复杂 SQL 在 resources/mapper/*.xml
├── entity        # 数据库实体（同时作为响应模型）
├── dto           # 请求/响应 DTO
├── auth          # JwtUtil、登录拦截器
├── common        # 统一异常与 {"error": "..."} 响应
└── config        # CORS、拦截器注册
```

## 配置（多环境 profile）

配置文件位于 `src/main/resources/`：

| 文件 | 用途 | 激活方式 |
| --- | --- | --- |
| `application.yml` | 公共配置（应用名、端口、MyBatis、JWT 有效期） | 始终加载 |
| `application-dev.yml` | 开发环境：本地 MySQL、开发 JWT 密钥、`context-path: /` | 默认激活 |
| `application-prod.yml` | 生产环境：数据库/密钥全部来自环境变量、`context-path: /meal` | `SPRING_PROFILES_ACTIVE=prod` |
| `application-test.yml` | 测试环境：独立 `dinner_test` 库、端口 3001（个人开发可忽略） | `SPRING_PROFILES_ACTIVE=test` |

`application.yml` 通过 `spring.profiles.active: ${SPRING_PROFILES_ACTIVE:dev}` 选择环境，默认 dev，因此本地直接启动即可。生产通过环境变量切换：

```bash
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

> `.properties` 的中文注释会乱码（Spring Boot 的 `.properties` 加载器固定按 ISO-8859-1 读取），因此配置全部使用 UTF-8 的 YAML。

### 接口路径前缀

路径前缀通过 Spring Boot 的 `server.servlet.context-path` 配置，**不需要改 Controller**：

| 环境 | 配置 | 实际接口 |
| --- | --- | --- |
| dev | `context-path: /` | `/api/restaurants`、`/api/lottery/restaurant` |
| prod | `context-path: /meal`（默认） | `/meal/api/restaurants`、`/meal/api/lottery/restaurant` |

生产默认 `/meal`，正好与前端 `.env.production` 的 `VITE_API_BASE_URL=/meal/api` 对齐，Nginx 直接透传即可。可以在 `application-prod.yml` 中修改，也可以用环境变量覆盖：

```bash
# 保持默认 /meal
SERVER_SERVLET_CONTEXT_PATH=/meal java -jar app.jar

# 改回无前缀，接口仍是 /api/**
SERVER_SERVLET_CONTEXT_PATH=/ java -jar app.jar
```

> Windows 的 Git Bash 会把以 `/` 开头的参数当作路径进行转换（例如 `/custom` 可能变成 `C:/Program Files/Git/custom`）。本地用 Git Bash 测试自定义前缀时加 `MSYS_NO_PATHCONV=1`，Linux 服务器上没有这个问题。

`WebConfig` 中拦截器的路径（`/api/**`）是相对于 context-path 的，所以改前缀后登录校验仍然生效，无需改代码。

### 环境变量

`application-prod.yml` 不写死敏感信息，以下变量必须提供，缺失时启动失败：

| 环境变量 | 对应配置 | 示例 |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | 激活的 profile | `prod` |
| `SPRING_DATASOURCE_URL` | `spring.datasource.url` | `jdbc:mysql://127.0.0.1:3306/dinner?useSSL=false&serverTimezone=UTC` |
| `SPRING_DATASOURCE_USERNAME` | `spring.datasource.username` | `root` |
| `SPRING_DATASOURCE_PASSWORD` | `spring.datasource.password` | `your-password` |
| `APP_JWT_SECRET` | `app.jwt.secret` | `dinner-prod-secret-key-2026-secure` |
| `SERVER_SERVLET_CONTEXT_PATH` | `server.servlet.context-path` | `/meal`（默认），`/` 表示无前缀 |
| `SERVER_PORT` | `server.port` | `3000` |

数据库建表脚本见 `../server/init.sql`。

### 常见启动错误：缺少环境变量

```
Could not resolve placeholder 'APP_JWT_SECRET' in value "${APP_JWT_SECRET}" <-- "${app.jwt.secret}"
```

这是 prod profile 的**有意行为**：生产配置不提供默认 JWT 密钥，避免误用仓库里的开发值。容器启动时没有传入 `APP_JWT_SECRET`，创建 `jwtUtil` 就会失败；如果又配置了 `restart: unless-stopped`，表现就是容器反复重启、日志里反复出现同一段错误。

`SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` 缺失时同理（JWT 校验通过后会轮到数据源报错）。排查容器实际拿到的变量：

```bash
docker inspect dinner-backend --format '{{range .Config.Env}}{{println .}}{{end}}'
docker compose config      # 查看变量替换后的最终配置
```

按下方 Docker 或 jar 部署章节补齐环境变量后重建容器即可。生产环境请使用自己生成的随机密钥，不要直接沿用仓库里的示例值。

## Mapper 与 SQL 的组织

MyBatis 支持注解和 XML 混用，本项目按复杂度分工：

- 简单单表 CRUD（`INSERT` / `UPDATE` / `DELETE` / 无条件查询）保留在 Mapper 接口的 `@Insert`、`@Update`、`@Delete`、`@Select` 注解上。
- 复杂 SQL（多表 `JOIN`、`GROUP BY`、动态 `<if>` 等）放在 `src/main/resources/mapper/*.xml`，接口中只保留方法签名。

约定：

1. XML 的 `namespace` 必须是 Mapper 接口的全限定名，例如 `com.qianzhipeng.meal.mapper.RestaurantMapper`。
2. `<select>` / `<insert>` 的 `id` 必须与方法名一致。
3. 同一个方法不能同时在注解和 XML 中定义 SQL，否则启动时会报 `Mapped Statements collection already contains value for ...`。
4. `application.yml` 中的 `mybatis.mapper-locations` 已配置为 `classpath*:mapper/**/*.xml`；XML 放在 `src/main/resources` 下会被 Maven 自动打包，不需要额外改 `pom.xml`。
5. 已配置 `type-aliases-package`，XML 中可直接写 `resultType="Restaurant"`；列名与驼峰属性的映射仍由 `map-underscore-to-camel-case` 负责。

当前放在 XML 中的查询：

| XML | SQL id | 说明 |
| --- | --- | --- |
| `mapper/RestaurantMapper.xml` | `findAllByUserId` | 饭店列表，`LEFT JOIN dishes` + `COUNT` + `GROUP BY` |
| `mapper/DishMapper.xml` | `findEnabled` | 启用菜品，`JOIN restaurants` + 动态 `<if test="restaurantId != null">` |

新增复杂查询时，在接口里声明方法，然后在对应 XML 中补一条同 id 的语句即可。

## 本地启动

```bash
# 开发（默认激活 dev profile，读取 application-dev.yml）
./mvnw spring-boot:run

# 打包运行（同样默认 dev）
./mvnw clean package -DskipTests
java -jar target/meal-0.0.1-SNAPSHOT.jar
```

> 国内网络下建议先配置阿里云镜像（项目根目录已提供 `maven-settings.xml`）：
> `cp maven-settings.xml ~/.m2/settings.xml`，或单次执行 `./mvnw -s maven-settings.xml ...`。

服务监听 `3000`，接口为 `/api/**`，与前端 Vite 代理 `http://localhost:3000` 保持一致。

需要本地验证生产配置时，先提供生产环境变量，再激活 prod：

```bash
SPRING_PROFILES_ACTIVE=prod \
SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/dinner?useSSL=false&serverTimezone=UTC' \
SPRING_DATASOURCE_USERNAME=root \
SPRING_DATASOURCE_PASSWORD='@Qzp20030704' \
APP_JWT_SECRET='dinner-prod-secret-key-2026-secure' \
java -jar target/meal-0.0.1-SNAPSHOT.jar
```

## Docker 构建与运行

项目内提供：

- `Dockerfile`：多阶段构建（`maven:3.9-eclipse-temurin-25` 构建 → `eclipse-temurin:25-jre` 运行）
- `maven-settings.xml`：阿里云 Maven 镜像配置，构建时自动生效
- `.dockerignore`
- `compose.yml`：服务名 / 容器名 / 镜像名沿用原 Node 版的 `dinner-backend`

### Maven 依赖加速（国内）

Dockerfile 会把 `maven-settings.xml` 复制到镜像内的 `/root/.m2/settings.xml`，Maven 自动读取，因此直接构建即可：

```bash
docker compose build
```

同时使用了 BuildKit 的 cache mount 复用 `/root/.m2/repository`：

- 第一次构建：仍需下载基础镜像和全部依赖，但仓库走阿里云，通常几十秒内完成
- 之后修改源码重建：依赖已在缓存中，只有 `mvn package` 需要执行
- 若 Docker 版本较老不支持 BuildKit，可先 `export DOCKER_BUILDKIT=1`（Docker Desktop 默认已开启）

如需换成公司私有 Nexus，修改 `maven-settings.xml` 里的 `<url>` 和 `<mirrorOf>` 即可。

```bash
cd server-java/meal

# 方式一：直接构建镜像
docker build -t dinner-backend:latest .

# 方式二：使用 compose（推荐）
docker compose up -d --build

# 查看日志
docker compose logs -f dinner-backend

# 停止并移除容器
docker compose down
```

`compose.yml` 已设置 `SPRING_PROFILES_ACTIVE=prod`，数据库、JWT、接口前缀均支持通过宿主机环境变量覆盖：

```bash
# MySQL 是名为 mysql 的容器（默认）
docker compose up -d --build

# MySQL 在宿主机
DB_HOST=host.docker.internal docker compose up -d --build

# 自定义密码与 JWT 密钥
DB_PASSWORD='your-password' JWT_SECRET='your-prod-secret' docker compose up -d --build

# 自定义接口前缀（默认 /meal，即 /meal/api/**；设为 / 则回到 /api/**）
API_CONTEXT_PATH=/meal docker compose up -d --build
```

直接 `docker run` 时需要显式提供生产环境变量：

```bash
docker run -d --name dinner-backend -p 3000:3000 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/dinner?useSSL=false&serverTimezone=UTC' \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD='your-password' \
  -e APP_JWT_SECRET='dinner-prod-secret-key-2026-secure' \
  dinner-backend:latest
```

> `compose.yml` 默认使用 compose 自建的 `meal_default` 网络，因此数据库容器 `mysql` 需要与该服务在同一网络（与原 Node compose 的约定一致）。若数据库在已有网络中，请为服务补充 `networks` 配置。

容器内可通过 `JAVA_OPTS` 调整 JVM 参数，例如：

```bash
JAVA_OPTS="-Xms256m -Xmx512m" docker compose up -d
```

## jar 包单独部署到服务器

### 1. 构建 jar

在具备 JDK 25 的机器上：

```bash
cd server-java/meal
./mvnw clean package -DskipTests        # Linux / macOS / Git Bash
# mvnw.cmd clean package -DskipTests    # Windows CMD
```

产物：`target/meal-0.0.1-SNAPSHOT.jar`。也可以在本地构建后只上传 jar，服务器只安装 JRE 25 即可。

### 2. 上传到服务器

```bash
ssh root@your-server "mkdir -p /opt/meal"
scp target/meal-0.0.1-SNAPSHOT.jar root@your-server:/opt/meal/app.jar
```

### 3. 前台启动（调试用）

```bash
cd /opt/meal
# 先按下方“使用环境变量”导出配置，并激活 prod
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

### 4. 后台启动（nohup）

先导出生产环境变量（prod profile 缺少这些变量会启动失败）：

```bash
export SPRING_PROFILES_ACTIVE='prod'
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/dinner?useSSL=false&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='@Qzp20030704'
export APP_JWT_SECRET='dinner-prod-secret-key-2026-secure'
# 接口前缀，默认 /meal；设为 / 则接口为 /api/**
export SERVER_SERVLET_CONTEXT_PATH='/meal'

cd /opt/meal
nohup java -Xms256m -Xmx512m -jar app.jar > app.log 2>&1 &
echo $! > app.pid

# 查看日志
tail -f app.log

# 停止
kill "$(cat /opt/meal/app.pid)"
```

也可以直接用命令行参数：

```bash
java -jar app.jar \
  --spring.profiles.active=prod \
  --server.port=3000 \
  --server.servlet.context-path=/meal \
  --spring.datasource.url='jdbc:mysql://127.0.0.1:3306/dinner?useSSL=false&serverTimezone=UTC' \
  --spring.datasource.username=root \
  --spring.datasource.password='@Qzp20030704' \
  --app.jwt.secret='dinner-prod-secret-key-2026-secure'
```

或把生产配置放到外部文件 `/opt/meal/application-prod.yml`，启动时以目录方式加载：

```bash
java -jar app.jar \
  --spring.profiles.active=prod \
  --spring.config.additional-location=file:/opt/meal/
```

### 5. systemd 托管（推荐生产）

创建 `/etc/systemd/system/meal.service`：

```ini
[Unit]
Description=meal Spring Boot backend
After=network.target

[Service]
Type=simple
WorkingDirectory=/opt/meal
Environment="SPRING_PROFILES_ACTIVE=prod"
Environment="SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/dinner?useSSL=false&serverTimezone=UTC"
Environment="SPRING_DATASOURCE_USERNAME=root"
Environment="SPRING_DATASOURCE_PASSWORD=@Qzp20030704"
Environment="APP_JWT_SECRET=dinner-prod-secret-key-2026-secure"
Environment="SERVER_SERVLET_CONTEXT_PATH=/meal"
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar /opt/meal/app.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now meal
sudo systemctl status meal
sudo journalctl -u meal -f      # 实时日志
sudo systemctl restart meal
sudo systemctl stop meal
```

### 6. 防火墙与反向代理

```bash
# firewalld
sudo firewall-cmd --permanent --add-port=3000/tcp
sudo firewall-cmd --reload

# 或 ufw
sudo ufw allow 3000/tcp
```

若通过 Nginx 暴露给前端（前端 `VITE_API_BASE_URL=/meal/api`），并且后端使用默认 `context-path=/meal`，直接透传即可：

```nginx
location /meal/api/ {
    # 注意：这里不要写成 /api/，否则会把 /meal 前缀去掉，后端反而匹配不到
    proxy_pass http://127.0.0.1:3000;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

如果通过 `SERVER_SERVLET_CONTEXT_PATH=/` 让后端回到 `/api/**`，则 Nginx 需要去掉 `/meal` 前缀：

```nginx
location /meal/api/ {
    proxy_pass http://127.0.0.1:3000/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

## 接口清单

除 `/api/user/**` 外，其余接口都需要请求头 `Authorization: Bearer <token>`。

| 方法 | 路径 | 请求体/参数 | 成功响应 |
| --- | --- | --- | --- |
| POST | `/api/user/register` | `{username, password}` | `{user:{id,username}, token}` |
| POST | `/api/user/login` | `{username, password}` | `{user:{id,username}, token}` |
| GET | `/api/restaurants` | - | `[{id,user_id,name,enabled,created_at,dish_count}]` |
| POST | `/api/restaurants` | `{name}` | `{id,user_id,name,enabled}` |
| PUT | `/api/restaurants/{id}/toggle` | `{enabled}` | `{success:true}` |
| DELETE | `/api/restaurants/{id}` | - | `{success:true}` |
| GET | `/api/dishes/enabled?restaurantId=` | `restaurantId` 可选 | `[{...,restaurant_name}]` |
| GET | `/api/dishes/{restaurantId}` | - | 该饭店全部菜品 |
| POST | `/api/dishes` | `{restaurant_id, name, price}` | `{id,restaurant_id,name,price,enabled}` |
| PUT | `/api/dishes/{id}/toggle` | `{enabled}` | `{success:true}` |
| DELETE | `/api/dishes/{id}` | - | `{success:true}` |
| GET | `/api/lottery/restaurant` | - | 随机启用的饭店 |
| GET | `/api/lottery/dish?restaurantId=` | `restaurantId` 可选 | 随机启用的菜品 |

错误统一返回 `{"error": "错误信息"}`，状态码与原 Express 实现一致（未登录/令牌失效 401、参数或业务校验 400、抽奖无数据 404、其他异常 500）。

## 兼容性说明

- 响应字段使用 snake_case（`user_id`、`restaurant_id`、`restaurant_name`、`dish_count`、`created_at`）。
- `enabled` 返回数字 `1` / `0`，与 `mysql2` 一致。
- JWT 密钥与载荷（`userId`、`iat`、`exp`）和 Node 版一致，旧 token 仍然有效。
- 数据库中既有的 `$2b$` bcrypt 哈希可直接登录。
- `created_at` 为 `LocalDateTime` 序列化（如 `2026-11-13T03:51:30`），原 Node 版为带 `Z` 的 ISO 字符串；前端未使用该字段。
- 前端 `.env` 中的 `VITE_API_BASE_URL=/meal/api` 需要由部署网关把 `/meal/api` 转发到本服务的 `/api`（原 Node 版同样如此）。
