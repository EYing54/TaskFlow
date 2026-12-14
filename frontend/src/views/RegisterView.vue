<template>
  <main class="auth-container">
    <form class="auth-card" novalidate @submit.prevent="register">
      <!-- 页面标题 -->
      <header class="auth-header">
        <h1 class="auth-title md-headline-large">创建账号</h1>

        <p class="auth-subtitle md-body-medium">创建你的个人任务管理账号。</p>
      </header>

      <!-- 注册表单 -->
      <div class="auth-fields">
        <!-- 用户名 -->
        <div class="md-field">
          <label for="register-username" class="md-field__label">
            用户名
          </label>

          <input
            id="register-username"
            v-model="username"
            type="text"
            class="md-field__control"
            placeholder="输入用户名"
            autocomplete="username"
            maxlength="20"
            aria-describedby="username-hint"
            :disabled="loading"
            required
          />

          <p id="username-hint" class="md-field__supporting-text">
            用户名长度为3-20个字符
          </p>
        </div>

        <!-- 昵称 -->
        <div class="md-field">
          <label for="register-nickname" class="md-field__label">
            昵称（选填）
          </label>

          <input
            id="register-nickname"
            v-model="nickname"
            type="text"
            class="md-field__control"
            placeholder="输入昵称"
            autocomplete="nickname"
            maxlength="50"
            :disabled="loading"
          />
        </div>

        <!-- 密码 -->
        <div class="md-field">
          <label for="register-password" class="md-field__label"> 密码 </label>

          <input
            id="register-password"
            v-model="password"
            type="password"
            class="md-field__control"
            placeholder="设置密码"
            autocomplete="new-password"
            maxlength="32"
            aria-describedby="password-hint"
            :disabled="loading"
            required
          />

          <p id="password-hint" class="md-field__supporting-text">
            密码长度为6-32个字符，且不超过72字节
          </p>
        </div>

        <!-- 确认密码 -->
        <div class="md-field">
          <label for="register-confirm-password" class="md-field__label">
            确认密码
          </label>

          <input
            id="register-confirm-password"
            v-model="confirmPassword"
            type="password"
            class="md-field__control"
            placeholder="再次输入密码"
            autocomplete="new-password"
            maxlength="32"
            :disabled="loading"
            required
          />
        </div>
      </div>

      <!-- 错误提示 -->
      <p v-if="message" class="auth-message md-body-medium" role="alert">
        {{ message }}
      </p>

      <!-- 注册按钮 -->
      <button
        type="submit"
        class="md-button md-button--filled auth-submit"
        :disabled="loading"
      >
        {{ loading ? "注册中..." : "创建账号" }}
      </button>

      <!-- 加载状态 -->
      <progress
        v-if="loading"
        class="auth-progress"
        aria-label="正在注册"
      ></progress>

      <hr class="md-divider" />

      <!-- 登录入口 -->
      <div class="auth-switch">
        <span class="md-body-medium"> 已有账号？ </span>

        <RouterLink to="/login" class="md-button md-button--text">
          返回登录
        </RouterLink>
      </div>
    </form>
  </main>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";

import { userRegister } from "../api/user";

const router = useRouter();

// 注册表单
const username = ref("");
const nickname = ref("");
const password = ref("");
const confirmPassword = ref("");

// 页面状态
const loading = ref(false);
const message = ref("");

// 用户注册
const register = async () => {
  if (loading.value) {
    return;
  }

  message.value = "";

  const normalizedUsername = username.value.trim();
  const normalizedNickname = nickname.value.trim();

  // 校验用户名长度
  if (normalizedUsername.length < 3 || normalizedUsername.length > 20) {
    message.value = "用户名长度应为3-20个字符";

    return;
  }

  // 校验密码是否为空
  if (!password.value.trim()) {
    message.value = "密码不能为空";

    return;
  }

  // 校验密码字符长度
  if (password.value.length < 6 || password.value.length > 32) {
    message.value = "密码长度应为6-32个字符";

    return;
  }

  // 校验BCrypt密码字节长度
  if (new TextEncoder().encode(password.value).length > 72) {
    message.value = "密码字节长度不能超过72";

    return;
  }

  // 校验两次输入的密码
  if (password.value !== confirmPassword.value) {
    message.value = "两次输入的密码不一致";

    return;
  }

  loading.value = true;

  try {
    await userRegister(normalizedUsername, password.value, normalizedNickname);

    // 注册成功后返回登录页面
    await router.replace({
      path: "/login",
      query: {
        registered: "true",
      },
    });
  } catch (error) {
    message.value = error.response?.data?.message || "注册失败，请检查后端服务";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped src="../assets/styles/auth.css"></style>
