<template>
  <div class="auth-container">
    <form class="auth-card" @submit.prevent="login">
      <h2>TaskFlow</h2>
      <p class="auth-subtitle">用户登录</p>

      <input
        v-model="username"
        type="text"
        placeholder="用户名"
        autocomplete="username"
      />

      <input
        v-model="password"
        type="password"
        placeholder="密码"
        autocomplete="current-password"
      />

      <button type="submit" :disabled="loading">
        {{ loading ? "登录中..." : "登录" }}
      </button>

      <p
        v-if="message"
        class="auth-message"
        :class="{ success: registrationSuccess }"
      >
        {{ message }}
      </p>

      <p class="auth-link">
        还没有账号？
        <router-link to="/register">立即注册</router-link>
      </p>
    </form>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { userLogin } from "../api/user";

const route = useRoute();
const router = useRouter();

const username = ref("");
const password = ref("");
const loading = ref(false);

const registrationSuccess = ref(route.query.registered === "true");

const message = ref(registrationSuccess.value ? "注册成功，请登录" : "");

const login = async () => {
  message.value = "";
  registrationSuccess.value = false;

  if (!username.value.trim() || !password.value) {
    message.value = "请输入用户名和密码";
    return;
  }

  loading.value = true;

  try {
    await userLogin(username.value.trim(), password.value);

    await router.replace("/tasks");
  } catch (error) {
    message.value = error.response?.data?.message || "登录失败，请检查后端服务";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped src="../assets/auth.css"></style>
