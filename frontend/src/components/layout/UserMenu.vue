<template>
  <div class="user-menu">
    <!-- 用户信息 -->
    <div class="user-information">
      <div class="avatar" aria-hidden="true">
        {{ avatarText }}
      </div>

      <div class="user-text">
        <span class="nickname md-title-medium">
          {{ user?.nickname || "当前用户" }}
        </span>

        <span class="username md-body-small">
          {{ user?.username || "" }}
        </span>
      </div>
    </div>

    <!-- 退出登录 -->
    <button
      type="button"
      class="md-button md-button--outlined logout-button"
      :disabled="loading"
      @click="logout"
    >
      <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
        <path
          d="M10.09 15.59 11.5 17l5-5-5-5-1.41 1.41L12.67 11H3v2h9.67l-2.58 2.59ZM19 3H5c-1.1 0-2 .9-2 2v4h2V5h14v14H5v-4H3v4c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2Z"
        />
      </svg>

      {{ loading ? "退出中..." : "退出登录" }}
    </button>

    <!-- 错误提示 -->
    <p v-if="message" class="error-message md-body-small" role="alert">
      {{ message }}
    </p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";

import { getCurrentUser, userLogout } from "../../api/user";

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
  if (loading.value) {
    return;
  }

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

  padding: var(--app-spacing-6) var(--app-spacing-2) 0;

  border-top: 1px solid var(--md-sys-color-outline-variant);
}

/* 用户信息 */
.user-information {
  display: flex;
  align-items: center;

  gap: var(--app-spacing-3);

  margin-bottom: var(--app-spacing-4);
}

/* 用户头像 */
.avatar {
  display: grid;
  place-items: center;

  width: 40px;
  height: 40px;

  flex-shrink: 0;

  border-radius: var(--md-sys-shape-corner-full);

  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);

  font-size: var(--md-sys-typescale-title-medium-size);
  font-weight: var(--md-sys-typescale-title-medium-weight);
}

/* 用户文字信息 */
.user-text {
  display: flex;
  flex-direction: column;

  gap: var(--app-spacing-1);

  min-width: 0;
}

.nickname {
  color: var(--md-sys-color-on-surface);
}

.username {
  color: var(--md-sys-color-on-surface-variant);
}

.nickname,
.username {
  overflow: hidden;

  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 退出登录按钮布局 */
.logout-button {
  width: 100%;
}

/* 错误提示 */
.error-message {
  margin: var(--app-spacing-3) 0 0;

  color: var(--md-sys-color-error);
}
</style>
