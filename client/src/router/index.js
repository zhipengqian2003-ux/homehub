import { createRouter, createWebHistory } from "vue-router";

// 跟随 Vite 的 base（由 API_PREFIX 决定）：开发为 "/"，生产为 "/homehub/"
const BASE_PATH = import.meta.env.BASE_URL.replace(/\/+$/, "");

const routes = [
  { path: "/", redirect: "/lottery" }, // 访问 <BASE_PATH>/ → 跳到 <BASE_PATH>/lottery
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
    meta: { noAuth: true },
  },
  {
    path: "/lottery",
    name: "Lottery",
    component: () => import("../views/Lottery.vue"),
  },
  {
    path: "/weight",
    name: "Weight",
    component: () => import("../views/Weight.vue"),
  },
  {
    path: "/admin",
    name: "Admin",
    component: () => import("../views/Admin.vue"),
  },
  {
    path: "/settings",
    name: "Settings",
    component: () => import("../views/Settings.vue"),
  },
];

const router = createRouter({
  history: createWebHistory(BASE_PATH),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token");
  if (!to.meta.noAuth && !token) {
    next("/login");
  } else {
    next();
  }
});

export default router;
