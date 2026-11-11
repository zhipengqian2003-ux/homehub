# ---------- 阶段 1：构建 ----------
FROM node:20-alpine AS builder

WORKDIR /app

# 先只拷依赖清单，利用 Docker 层缓存
COPY package.json package-lock.json ./
RUN npm i

# 再拷源码（.dockerignore 已排除 node_modules / dist）
COPY . .

# vite build（会自动读取 .env.production）
RUN npm run build

# ---------- 阶段 2：运行 ----------
FROM nginx:alpine

RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]