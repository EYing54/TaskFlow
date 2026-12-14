import { createRouter, createWebHistory } from "vue-router";

import Login from "../components/Login.vue";
import Register from "../components/Register.vue";
import TaskView from "../views/TaskView.vue";

import { getCurrentUser } from "../api/user";

const routes = [
  {
    path: "/",
    redirect: "/tasks",
  },

  {
    path: "/login",
    name: "Login",
    component: Login,

    meta: {
      guestOnly: true,
    },
  },

  {
    path: "/register",
    name: "Register",
    component: Register,

    meta: {
      guestOnly: true,
    },
  },

  {
    path: "/tasks",
    name: "Tasks",
    component: TaskView,

    meta: {
      requiresAuth: true,
    },
  },

  {
    path: "/dashboard",
    name: "Dashboard",

    component: () => import("../views/DashboardView.vue"),

    meta: {
      requiresAuth: true,
    },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 全局路由守卫
router.beforeEach(async (to) => {
  if (!to.meta.requiresAuth && !to.meta.guestOnly) {
    return true;
  }

  let isAuthenticated = false;

  try {
    await getCurrentUser();

    isAuthenticated = true;
  } catch {
    isAuthenticated = false;
  }

  if (to.meta.requiresAuth && !isAuthenticated) {
    return {
      name: "Login",
    };
  }

  if (to.meta.guestOnly && isAuthenticated) {
    return {
      name: "Tasks",
    };
  }

  return true;
});

export default router;
