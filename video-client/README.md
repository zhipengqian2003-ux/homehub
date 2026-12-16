# homehub 视频通话前端

独立的视频通话 Web 前端，与 `../client`（dinner 抽奖前端）共用 `../server-java` 后端。

- 技术栈：Vue 3 + Vue Router + Vite，无 UI 框架
- 通话方式：WebRTC P2P（mesh），服务端只做信令转发
- 账号体系：直接复用后端的 `/api/video/user/login`、`/api/video/user/register` 与 JWT
- 访问前缀：`/video`

## 本地开发

1. 启动后端（默认 8080 端口，context-path 为 `/homehub`）：

```bash
cd ../server-java
./mvnw spring-boot:run
```

2. 启动本前端：

```bash
npm install
npm run dev
```

3. 浏览器打开 <http://localhost:5174/video>，使用已有 dinner 账号登录。

准备两台设备（或两个浏览器窗口，其中一个使用无痕模式）输入相同房间号即可通话。

## 目录结构

```
src/
├── api/                 # fetch 封装 + 登录/注册
├── components/
│   └── MediaVideo.vue   # 把 MediaStream 绑定到 <video>
├── composables/
│   └── useVideoCall.js  # WebSocket 信令 + RTCPeerConnection
├── views/
│   ├── Login.vue
│   ├── Home.vue         # 输入房间号 / 昵称
│   └── Call.vue         # 视频画面与控制按钮
└── router/index.js
```

## 信令协议（WebSocket `/api/ws?token=<JWT>`）

客户端 → 服务端：

| type | 字段 | 说明 |
| --- | --- | --- |
| `join` | `room`, `name` | 加入房间（1-64 位字母/数字/`_`/`-`） |
| `offer` | `target`, `sdp` | 向目标成员发起 WebRTC offer |
| `answer` | `target`, `sdp` | 应答 |
| `ice` | `target`, `candidate` | ICE candidate |
| `leave` | — | 离开房间 |
| `ping` | — | 保活 |

服务端 → 客户端：`joined`、`peer-joined`、`peer-left`、`offer`、`answer`、`ice`、`error`、`pong`。
房间和成员保存在内存中，服务重启后清空。

## 环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `API_PREFIX` | dev / prod 均 `/homehub` | **统一外层前缀**，与后端 `context-path` 一致；video 接口为 `${API_PREFIX}/api/video`，信令为 `${API_PREFIX}/api/ws` |
| `VITE_WS_BASE_URL` | 同源 `${API_PREFIX}` | 可选，跨域部署时指定信令基址（代码会再拼 `/api/ws`），例如 `wss://example.com/homehub` |
| `VITE_ICE_SERVERS` | 公共 STUN | JSON 数组，可追加 TURN |
| `VITE_WEB_BASE_URL` | 空 | 复制邀请链接时使用的外网 Web 地址，例如 `https://example.com/video`。APK 页面源是 `localhost`，必须设置才能生成可分享的外网链接；网页端留空即可用 `location.origin` |

用户名、昵称和最近使用的房间号会保存在当前浏览器/App 的本地存储中；密码不由应用明文保存，可使用系统密码管理器记住。

> `API_PREFIX` 由 `vite.config.js` 通过 `envPrefix: ['VITE_', 'API_']` 暴露给代码，因此可以直接读取 `import.meta.env.API_PREFIX`。

公网/跨 NAT 通话需要 TURN（只靠 STUN 在部分网络下会连不通），例如：

```env
VITE_ICE_SERVERS=[{"urls":"stun:stun.l.google.com:19302"},{"urls":"turn:turn.example.com:3478","username":"user","credential":"pass"}]
```

## 打包 Android APK（Capacitor）

仓库里已生成 Capacitor Android 工程 `android/`，页面资源会打包进 APK，不依赖 Vite dev server。

前提：JDK 21+、Android SDK（`platforms;android-37.0`、`build-tools;37.0.0`、`platform-tools`）。本机示例把 SDK 装在 `D:\Android\Sdk`，`android/local.properties` 的 `sdk.dir` 指向它（该文件不入库，换机器需自行创建）。

1. 修改 `.env.capacitor`，把地址换成**运行后端的电脑**的局域网 IP：

```env
API_PREFIX=/homehub
VITE_BASE_PATH=/
VITE_API_BASE_URL=http://192.168.x.x:8080/homehub/api/video
VITE_WS_BASE_URL=ws://192.168.x.x:8080/homehub
```

2. 构建：

```bash
npm run build:android
```

产物：`android/app/build/outputs/apk/debug/app-debug.apk`

3. 安装（手机开启 USB 调试并连接电脑）：

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

也可以直接把 APK 传到手机上安装。

注意事项：

- 手机和电脑必须在同一局域网，且手机的请求能到达电脑的 8080 端口（Windows 防火墙需放行 Java/8080）。
- APK 内页面源是 `http://localhost`，所以接口和信令必须用绝对地址；`.env.capacitor` 里的 `VITE_API_BASE_URL`、`VITE_WS_BASE_URL` 就是为此准备的。电脑 IP 变化后要改这里并重新构建。
- 为本地联调，`capacitor.config.json` 使用了 `androidScheme: "http"`、`cleartext: true`、`allowMixedContent: true`；正式发布应改为 HTTPS/WSS，并去掉这些调试项。
- 首次进入通话会请求相机/麦克风运行时权限，`AndroidManifest.xml` 已声明 `CAMERA`、`RECORD_AUDIO`、`MODIFY_AUDIO_SETTINGS`。
- 只改 Web 代码时也要重新 `npm run build:android`（或先 `npm run sync:android`，再用 Android Studio 运行）。

## Docker 构建与部署

本目录有独立的 `Dockerfile` 和 `compose.yml`，只负责视频前端。前端容器接入外层 Nginx 使用的共享 Docker 网络 `proxy-network`，由外层 Nginx 按 `/video/` 转发页面，并将 `/homehub/api/video/`、`/homehub/api/ws` 转发给 Java 后端。后端和前端仍各自使用自己的 Compose 文件。

先确认网络管理项目已创建 `proxy-network` 和 `database-network`，在 `server-java/` 按该目录 README 配好 `.env` 并启动后端，再在本目录执行：

```bash
docker compose up -d --build
```

视频网页通过外层 Nginx 访问：`http://服务器地址/video/`。视频前端容器不直接映射宿主机端口。

在服务器部署时，本地分别构建后将 `homehub-backend:latest` 与 `homehub-video-frontend:latest` 镜像传到服务器；服务器每个项目目录保留单独 Compose 文件，去掉 `build` 后使用已载入镜像启动。外层 Nginx 需要把 `/video/` 转发到 `homehub-video-frontend:80`，把 `/homehub/api/video/` 与 `/homehub/api/ws` 转发到 Java 后端。浏览器摄像头/麦克风在非 localhost 地址需要 HTTPS。

构建：

```bash
npm run build
```

产物在 `dist/`，需要和 `${API_PREFIX}/api/video`、`${API_PREFIX}/api/ws` 部署在同一站点（或配置 `VITE_WS_BASE_URL` 指向信令基址）。下面的 Nginx 示例按后端默认端口 `8080` 编写；如通过 `SERVER_PORT` 改了端口，同步修改 `proxy_pass`。

后端生产默认外层前缀 `/homehub`，与 `client` 前端、本项目的 `.env.production` 保持一致，本项目的 `.env.production` 已配好：

```env
API_PREFIX=/homehub
```

只需改这一处即可整体切换前缀（记得重新 `npm run build`）。`VITE_WS_BASE_URL` 仍可用于跨域部署，支持相对基址（如 `/homehub`）和完整基址（如 `wss://example.com/homehub`），代码会再拼 `/api/ws`。

如果后端改为无外层前缀（`API_PREFIX=`），把 `.env.development` / `.env.production` 中的 `API_PREFIX` 留空，同时把下面 Nginx 示例里的 `/homehub/api/video/`、`/homehub/api/ws` 分别换成 `/api/video/`、`/api/ws`。

下面的 Nginx 示例按默认的 `/homehub` 前缀编写：

```nginx
server {
    listen 80;
    server_name example.com;

    root /usr/share/nginx/html; # 把构建产物放到 html/video/ 下

    # 视频通话前端
    location /video/ {
        try_files $uri $uri/ /video/index.html;
    }

    # 补齐不带斜杠的访问
    location = /video {
        return 301 /video/;
    }

    # video 模块 REST
    location /homehub/api/video/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # WebRTC 信令 WebSocket：/homehub/api/ws（必须转发 Upgrade）
    location = /homehub/api/ws {
        proxy_pass http://127.0.0.1:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_read_timeout 3600s;
    }
}
```

注意事项：

- 浏览器只在**安全上下文**（`https://` 或 `localhost` / `127.0.0.1`）下暴露 `navigator.mediaDevices`。用局域网 IP 以 `http://192.168.x.x:5174/video/` 访问时，摄像头/麦克风会被浏览器禁用（表现为 `Cannot read properties of undefined (reading 'getUserMedia')`）。常用解决方式：
  - 正式/联调环境统一走 HTTPS（Nginx + 证书），WebSocket 会随页面自动变成 `wss`；
  - 本地开发可用 Vite HTTPS（如 `@vitejs/plugin-basic-ssl`）以 `https://` 访问；
  - Chrome/Edge 临时调试可加启动参数：`--unsafely-treat-insecure-origin-as-secure=http://192.168.x.x:5174 --user-data-dir=C:\temp\chrome-insecure`；
  - Android Chrome 可通过 `chrome://inspect` 的 Port Forwarding 把电脑的 5174 映射到手机 `localhost:5174`。
- 房间是 mesh 拓扑，每人与其他所有成员单独建连；人数越多上行带宽压力越大，家庭/小组（2-6 人）够用。
- **回声**：两台设备放在同一房间、都开外放时，A 的麦克风会收到 B 音箱放出的、延迟后的 A 的声音。这部分声音不在 A 本地回声消除（AEC）的参考信号里，任何通话软件都压不掉，表现为“说完话约 1 秒后听到自己的回音 + 尾音刺啦”。测试和正式使用建议戴耳机，或把两台设备拉开、调低外放音量；靠近设备测试时也可以只保留一端开麦。
- JWT 通过 WebSocket 查询参数传递，生产环境建议使用 HTTPS 并避免在网关日志中记录完整 URL。
