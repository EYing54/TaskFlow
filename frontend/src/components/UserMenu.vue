<template>
  <div class="user-menu">
    <div class="user-information">
      <div class="avatar">
        {{ avatarText }}
      </div>

      <div class="user-text">
        <span class="nickname">
          {{ user?.nickname || "当前用户" }}
        </span>

        <span class="username">
          {{ user?.username || "" }}
        </span>
      </div>
    </div>

    <button
      type="button"
      class="logout-button"
      :disabled="loading"
      @click="logout"
    >
      {{ loading ? "退出中..." : "退出登录" }}
    </button>

    <p v-if="message" class="error-message" role="alert">
      {{ message }}
    </p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getCurrentUser, userLogout } from "../api/user";

const router = useRouter();

const user = ref(null);
const loading = ref(false);
const message = ref("");

// 获取头像显示文字
const avatarText = computed(() => {
  const name = user.value?.nickname || user.value?.username || "U";

  return Array.from(name)[0].toUpperCase();
});

// 获取当前登录用户
const loadUser = async () => {
  try {
    const response = await getCurrentUser();

    user.value = response.data;
  } catch (error) {
    if (error.response?.status === 401) {
      await router.replace("/login");
    } else {
      message.value = "用户信息加载失败";
    }
  }
};

// 退出登录
const logout = async () => {
  loading.value = true;
  message.value = "";

  try {
    await userLogout();

    await router.replace("/login");
  } catch (error) {
    message.value = error.response?.data?.message || "退出登录失败，请重试";
  } finally {
    loading.value = false;
  }
};

onMounted(loadUser);
</script>

<style scoped>
.user-menu {
  margin-top: auto;
  padding: 20px 12px 0;
  border-top: 1px solid #e5e5e5;
}

.user-information {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.avatar {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 50%;
  background: #e1e9e2;
  color: #397c65;
  font-size: 14px;
  font-weight: 600;
}

.user-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.nickname {
  color: #333;
  font-size: 13px;
  font-weight: 600;
}

.username {
  color: #999;
  font-size: 12px;
}

.nickname,
.username {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.logout-button {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: transparent;
  color: #666;
  font-size: 12px;
  cursor: pointer;
}

.logout-button:hover {
  border-color: #c66b64;
  color: #c66b64;
}

.logout-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error-message {
  margin: 10px 0 0;
  color: #c66b64;
  font-size: 12px;
}
</style>
