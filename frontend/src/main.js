import { createApp } from "vue";

import App from "./App.vue";
import router from "./router";
import request from "./utils/request";

import "./style.css";

// 全局响应拦截器
request.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const requestUrl = error.config?.url;

    if (
      status === 401 &&
      requestUrl !== "/auth/me" &&
      router.currentRoute.value.meta.requiresAuth
    ) {
      router.replace({ name: "Login" });
    }

    return Promise.reject(error);
  },
);

const app = createApp(App);

app.use(router);

app.mount("#app");
