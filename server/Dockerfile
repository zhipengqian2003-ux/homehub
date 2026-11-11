FROM node:22-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci --omit=dev
COPY . .
EXPOSE 3000
#Docker 可以检测到容器主进程是否退出，而 Node.js 的 app.js 正好就是容器的主进程。所以就不需要pm2进行启动了
CMD ["node", "app.js"]