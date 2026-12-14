<template>
  <main class="auth-container">
    <form class="auth-card" novalidate @submit.prevent="login">
      <!-- 页面标题 -->
      <header class="auth-header">
        <h1 class="auth-title md-headline-large">登录</h1>

        <p class="auth-subtitle md-body-medium">登录你的账号，管理日常任务。</p>
      </header>

      <!-- 登录表单 -->
      <div class="auth-fields">
        <!-- 用户名 -->
        <div class="md-field">
          <label for="login-username" class="md-field__label"> 用户名 </label>

          <input
            id="login-username"
            v-model="username"
            type="text"
            class="md-field__control"
            placeholder="输入用户名"
            autocomplete="username"
            :disabled="loading"
            required
          />
        </div>

        <!-- 密码 -->
        <div class="md-field">
          <label for="login-password" class="md-field__label"> 密码 </label>

          <input
            id="login-password"
            v-model="password"
            type="password"
            class="md-field__control"
            placeholder="输入密码"
            autocomplete="current-password"
            :disabled="loading"
            required
          />
        </div>
      </div>

      <!-- 操作反馈 -->
      <p
        v-if="message"
        class="auth-message md-body-medium"
        :class="{ success: registrationSuccess }"
        :role="registrationSuccess ? 'status' : 'alert'"
      >
        {{ message }}
      </p>

      <!-- 登录按钮 -->
      <button
        type="submit"
        class="md-button md-button--filled auth-submit"
        :disabled="loading"
      >
        {{ loading ? "登录中..." : "登录" }}
      </button>

      <!-- 加载状态 -->
      <progress
        v-if="loading"
        class="auth-progress"
        aria-label="正在登录"
      ></progress>

      <hr class="md-divider" />

      <!-- 注册入口 -->
      <div class="auth-switch">
        <span class="md-body-medium"> 还没有账号？ </span>

        <RouterLink to="/register" class="md-button md-button--text">
          创建账号
        </RouterLink>
      </div>
    </form>
  </main>
</template>

<script setup>
import { ref } from "vue";
import { useRoute, useRouter } from "vue-router";

import { userLogin } from "../api/user";

const route = useRoute();
const router = useRouter();

// 登录表单
const username = ref("");
const password = ref("");

// 页面状态
const loading = ref(false);

// 注册成功状态
const registrationSuccess = ref(route.query.registered === "true");

const message = ref(registrationSuccess.value ? "注册成功，请登录" : "");

// 用户登录
const login = async () => {
  if (loading.value) {
    return;
  }

  message.value = "";
  registrationSuccess.value = false;

  const normalizedUsername = username.value.trim();

  // 表单校验
  if (!normalizedUsername || !password.value) {
    message.value = "请输入用户名和密码";

    return;
  }

  loading.value = true;

  try {
    await userLogin(normalizedUsername, password.value);

    await router.replace("/tasks");
  } catch (error) {
    message.value = error.response?.data?.message || "登录失败，请检查后端服务";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped src="../assets/styles/auth.css"></style>
