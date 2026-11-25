import { createRouter, createWebHistory } from "vue-router";

const BASE_PATH = "/meal";

const routes = [
  { path: "/", redirect: "/lottery" }, // 访问 /meal/ → 跳到 /meal/lottery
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
];

const router = createRouter({
  history: createWebHistory("/meal"),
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
