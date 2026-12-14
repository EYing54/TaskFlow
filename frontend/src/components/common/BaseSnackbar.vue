<template>
  <Teleport to="body">
    <!-- 无障碍状态通知 -->
    <div class="screen-reader-only" role="status" aria-atomic="true">
      {{ notification?.message || "" }}
    </div>

    <!-- Snackbar -->
    <Transition name="snackbar">
      <div
        v-if="notification"
        class="snackbar"
        @mouseenter="clearTimer"
        @mouseleave="startTimer"
        @focusin="clearTimer"
        @focusout="handleFocusOut"
      >
        <span class="snackbar-message md-body-medium">
          {{ notification.message }}
        </span>

        <button
          type="button"
          class="snackbar-close md-icon-button"
          aria-label="关闭提示"
          @click="dismiss"
        >
          <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
            <path
              d="M18.3 5.71 12 12l6.3 6.29-1.41 1.42L12 13.41l-6.29 6.3L4.29 18.3 10.59 12 4.29 5.71 5.71 4.29 12 10.59l6.29-6.3z"
            />
          </svg>
        </button>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { watch, onBeforeUnmount } from "vue";

const props = defineProps({
  notification: {
    type: Object,
    default: null,
  },

  duration: {
    type: Number,
    default: 5000,
  },
});

const emit = defineEmits(["close"]);

let timer = null;

// 清除定时器
const clearTimer = () => {
  if (timer !== null) {
    clearTimeout(timer);

    timer = null;
  }
};

// 关闭提示
const dismiss = () => {
  clearTimer();

  emit("close");
};

// 启动自动关闭定时器
const startTimer = () => {
  clearTimer();

  if (!props.notification) {
    return;
  }

  timer = setTimeout(() => {
    dismiss();
  }, props.duration);
};

// 焦点离开Snackbar后恢复计时
const handleFocusOut = (event) => {
  if (!event.currentTarget.contains(event.relatedTarget)) {
    startTimer();
  }
};

// 新消息出现时重新计时
watch(() => props.notification, startTimer, {
  immediate: true,
});

// 组件卸载时释放定时器
onBeforeUnmount(clearTimer);
</script>

<style scoped>
/* 无障碍通知区域 */
.screen-reader-only {
  position: absolute;

  width: 1px;
  height: 1px;

  padding: 0;
  margin: -1px;

  overflow: hidden;

  clip-path: inset(50%);

  white-space: nowrap;
}

/* Snackbar容器 */
.snackbar {
  position: fixed;

  z-index: 1000;

  left: 50%;
  bottom: 24px;

  transform: translateX(-50%);

  display: flex;
  align-items: center;
  gap: var(--app-spacing-4);

  width: max-content;
  max-width: min(560px, calc(100vw - 32px));

  min-height: 48px;

  padding: 4px 8px 4px 16px;

  border-radius: var(--md-sys-shape-corner-extra-small);

  background: var(--md-sys-color-inverse-surface);
  color: var(--md-sys-color-inverse-on-surface);

  box-shadow:
    0 2px 6px rgb(0 0 0 / 15%),
    0 1px 2px rgb(0 0 0 / 12%);
}

/* 提示文字 */
.snackbar-message {
  flex: 1;
  min-width: 0;

  overflow-wrap: anywhere;
}

/* 关闭按钮 */
.snackbar-close {
  width: 40px;
  height: 40px;

  color: var(--md-sys-color-inverse-on-surface);
}

.snackbar-close svg {
  width: 20px;
  height: 20px;
}

.snackbar-close:focus-visible {
  outline-color: var(--md-sys-color-inverse-primary);
}

/* 进入与离开动画 */
.snackbar-enter-active,
.snackbar-leave-active {
  transition:
    opacity var(--app-motion-duration-medium) var(--app-motion-easing-standard),
    transform var(--app-motion-duration-medium)
      var(--app-motion-easing-standard);
}

.snackbar-enter-from,
.snackbar-leave-to {
  opacity: 0;

  transform: translate(-50%, 16px);
}

@media (max-width: 720px) {
  .snackbar {
    bottom: 16px;

    width: calc(100vw - 32px);
  }
}
</style>
