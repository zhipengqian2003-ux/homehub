import { defineConfig, loadEnv } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  // 统一前缀：后端 context-path、前端部署 base、接口地址共用这一个值。
  // 开发环境留空（无前缀），生产默认 /homehub（见 .env.production）。
  const apiPrefix = (env.API_PREFIX || "").replace(/\/+$/, "");

  return {
    plugins: [vue()],
    // 部署访问前缀与后端接口前缀保持一致
    base: apiPrefix ? `${apiPrefix}/` : "/",
    // 让业务代码也能通过 import.meta.env.API_PREFIX 读取
    envPrefix: ["VITE_", "API_"],
    server: {
      host: "0.0.0.0",
      port: 5173,
      proxy: {
        // 本前端只调用 meal 模块；若本地也设置了 API_PREFIX，代理路径会自动跟随
        [`${apiPrefix}/api/meal`]: {
          target: "http://localhost:3000",
          changeOrigin: true,
        },
      },
    },
  };
});
