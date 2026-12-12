<template>
  <div class="auth-container">
    <form class="auth-card" @submit.prevent="register">
      <h2>TaskFlow</h2>
      <p class="auth-subtitle">创建账号</p>

      <input
        v-model="username"
        type="text"
        placeholder="用户名（3-20个字符）"
        autocomplete="username"
        maxlength="20"
      />

      <input
        v-model="nickname"
        type="text"
        placeholder="昵称（选填）"
        autocomplete="nickname"
        maxlength="50"
      />

      <input
        v-model="password"
        type="password"
        placeholder="密码（6-32个字符）"
        autocomplete="new-password"
        maxlength="32"
      />

      <input
        v-model="confirmPassword"
        type="password"
        placeholder="确认密码"
        autocomplete="new-password"
        maxlength="32"
      />

      <button type="submit" :disabled="loading">
        {{ loading ? "注册中..." : "注册" }}
      </button>

      <p v-if="message" class="auth-message">
        {{ message }}
      </p>

      <p class="auth-link">
        已有账号？
        <router-link to="/login">返回登录</router-link>
      </p>
    </form>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { userRegister } from "../api/user";

const router = useRouter();

const username = ref("");
const nickname = ref("");
const password = ref("");
const confirmPassword = ref("");

const loading = ref(false);
const message = ref("");

const register = async () => {
  message.value = "";

  const normalizedUsername = username.value.trim();

  if (normalizedUsername.length < 3 || normalizedUsername.length > 20) {
    message.value = "用户名长度应为3-20个字符";
    return;
  }

  if (!password.value.trim()) {
    message.value = "密码不能为空";
    return;
  }

  if (password.value.length < 6 || password.value.length > 32) {
    message.value = "密码长度应为6-32个字符";
    return;
  }

  if (new TextEncoder().encode(password.value).length > 72) {
    message.value = "密码字节长度不能超过72";
    return;
  }

  if (password.value !== confirmPassword.value) {
    message.value = "两次输入的密码不一致";
    return;
  }

  loading.value = true;

  try {
    await userRegister(
      normalizedUsername,
      password.value,
      nickname.value.trim(),
    );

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

<style scoped src="../assets/auth.css"></style>
