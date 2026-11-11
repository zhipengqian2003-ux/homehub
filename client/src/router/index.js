import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
    meta: { noAuth: true },
  },
  {
    path: "/",
    name: "Lottery",
    component: () => import("../views/Lottery.vue"),
  },
  {
    path: "/admin",
    name: "Admin",
    component: () => import("../views/Admin.vue"),
  },
];

const router = createRouter({
  history: createWebHistory("/meal"),
  // history: createWebHistory("/"),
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
