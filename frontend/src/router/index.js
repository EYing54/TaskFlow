import { createRouter, createWebHistory } from "vue-router";

import LoginView from "../views/LoginView.vue";
import RegisterView from "../views/RegisterView.vue";
import TaskView from "../views/TaskView.vue";

import WorkspaceLayout from "../layouts/WorkspaceLayout.vue";

import { getCurrentUser } from "../api/user";

const routes = [
  // 登录页面
  {
    path: "/login",
    name: "Login",
    component: LoginView,
    meta: {
      guestOnly: true,
    },
  },

  // 注册页面
  {
    path: "/register",
    name: "Register",
    component: RegisterView,
    meta: {
      guestOnly: true,
    },
  },

  // 已登录工作区
  {
    path: "/",
    component: WorkspaceLayout,
    meta: {
      requiresAuth: true,
    },

    children: [
      // 默认进入任务管理页面
      {
        path: "",
        redirect: {
          name: "Tasks",
        },
      },

      // 任务管理
      {
        path: "tasks",
        name: "Tasks",
        component: TaskView,
        meta: {
          hasSidebarContent: true,
        },
      },

      // 统计看板
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("../views/DashboardView.vue"),
      },
    ],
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
