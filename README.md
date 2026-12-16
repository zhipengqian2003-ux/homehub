# HomeHub

> 自托管的「家庭服务台」：视频通话 + 晚餐抽奖。

HomeHub 是给家庭 / 小圈子自用的服务，两个子系统共用同一套后端与账号体系：

- 📹 **视频通话**：基于 WebRTC 的 P2P 视频通话，两端输入相同房间号即可互通，支持网页与 Android App（Capacitor）。
- 🍜 **晚餐抽奖**：饭店 / 菜品管理、体重记录、随机抽奖，帮你决定「今晚吃什么」。

## ✨ 快速访问

| 入口 | 地址 |
| --- | --- |
| 🌐 视频通话（网页） | <https://qianzhipeng.online/video/> |
| 📱 Android App | ⬇️ [下载 APK](https://github.com/zhipengqian2003-ux/homehub/releases) |

> 网页端打开上面的链接，登录后输入相同房间号即可通话；APK 安装后的行为与网页端一致。

## 📱 下载 Android APK

<!-- APK 链接占位：把 APK 上传到 GitHub Releases 后，替换下面 href 为具体资产地址，
     例如 https://github.com/zhipengqian2003-ux/homehub/releases/latest/download/homehub-video.apk -->

<p align="center">
  <a href="https://github.com/zhipengqian2003-ux/homehub/releases">
    <img src="https://img.shields.io/badge/下载%20APK-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="下载 APK" />
  </a>
</p>

## 📷 界面预览

<!-- 图片占位 1：视频通话界面截图。
     请把下面的 src 替换成你的实际图片，例如 docs/images/video-call.png -->
<p align="center">
  <img src="https://placehold.co/760x440?text=视频通话界面截图" alt="视频通话界面截图" width="72%" />
</p>

<!-- 图片占位 2：晚餐抽奖界面截图。
     请把下面的 src 替换成你的实际图片，例如 docs/images/meal-lottery.png -->
<p align="center">
  <img src="https://placehold.co/760x440?text=晚餐抽奖界面截图" alt="晚餐抽奖界面截图" width="72%" />
</p>

<!-- 图片占位 3：Android App 手机端截图。
     请把下面的 src 替换成你的实际图片，例如 docs/images/android-app.png -->
<p align="center">
  <img src="https://placehold.co/360x760?text=Android%20App%20截图" alt="Android App 截图" width="34%" />
</p>

## 🧩 功能特性

- **视频通话**：房间号即连即通、前后摄像头切换、横屏 / 全屏、复制邀请链接（带房间号）
- **晚餐抽奖**：饭店与菜品管理、体重记录、随机抽取「今晚吃什么」
- **统一账号**：JWT 登录 + bcrypt 密码哈希，`meal` 与 `video` 各自独立用户表
- **多端**：Web 网页 + Android APK（Capacitor），API 与信令统一走 HTTPS / WSS

## 🏗️ 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 `server-java` | Java 25 · Spring Boot 4 · MyBatis · MySQL 8 · JWT · WebSocket |
| 视频前端 `video-client` | Vue 3 · Vite · WebRTC · Capacitor（Android） |
| 抽奖前端 `client` | Vue 3 · Vite |
| 部署 `deploy` | PowerShell + SSH + Docker Compose |

## 📁 目录结构

```
HomeHub
├── server-java/    # 后端（meal + video，Spring Boot 单体，一个 jar 一个端口）
├── video-client/   # 视频通话前端（Web + Android APK）
├── client/         # 晚餐抽奖前端（Web）
├── SQL/            # 一次性数据库迁移脚本（dinner → homehub）
└── deploy/         # 生产部署脚本（构建 + SSH 上传 + 健康检查）
```

## 🚀 本地开发

各子目录都有独立的 `README.md`，这里只列最快启动方式：

```bash
# 1. 启动后端（默认 8080，详见 server-java/README.md）
cd server-java
./mvnw spring-boot:run

# 2. 启动视频通话前端（默认 5174，详见 video-client/README.md）
cd ../video-client
npm install
npm run dev

# 3.（可选）启动晚餐抽奖前端（默认 5173）
cd ../client
npm install
npm run dev
```

## 📦 部署

生产环境用 Docker Compose 部署，发布脚本见 [deploy/README.md](deploy/README.md)：

```powershell
.\deploy\deploy-homehub.ps1
```

脚本会在本地构建后端与视频前端，通过 SSH 上传并在服务器更新 `javaserver` 与 `homehub-video-frontend` 两个容器，同时保留可回滚的镜像备份。
