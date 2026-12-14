<template>
  <dialog
    ref="dialog"
    class="md-dialog"
    :aria-labelledby="titleId"
    @close="emit('close')"
  >
    <!-- 弹窗标题 -->
    <header class="dialog-header">
      <h2 :id="titleId" class="dialog-title">
        {{ title }}
      </h2>

      <button
        type="button"
        class="md-icon-button"
        aria-label="关闭弹窗"
        @click="close"
      >
        <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
          <path
            d="M18.3 5.71 12 12l6.3 6.29-1.41 1.42L10.59 13.41l-6.3 6.3L2.88 18.3 9.17 12 2.88 5.7 4.29 4.29l6.3 6.3 6.3-6.3Z"
            transform="translate(1.4 0)"
          />
        </svg>
      </button>
    </header>

    <!-- 弹窗主体 -->
    <div class="dialog-content">
      <slot />
    </div>

    <!-- 弹窗操作区域 -->
    <footer class="dialog-actions">
      <slot name="actions" :close="close">
        <button type="button" class="md-button md-button--text" @click="close">
          关闭
        </button>
      </slot>
    </footer>
  </dialog>
</template>

<script setup>
import { ref, onMounted, useId } from "vue";

defineProps({
  title: {
    type: String,
    required: true,
  },
});

const emit = defineEmits(["close"]);

const dialog = ref(null);
const titleId = useId();

// 关闭弹窗
const close = () => {
  if (dialog.value?.open) {
    dialog.value.close();
  }
};

// 组件挂载后显示弹窗
onMounted(() => {
  if (dialog.value && !dialog.value.open) {
    dialog.value.showModal();
  }
});
</script>

<style scoped>
.md-dialog {
  width: 560px;
  max-width: calc(100vw - 32px);

  max-height: calc(100vh - 48px);
  max-height: calc(100dvh - 48px);

  padding: var(--app-spacing-6);
  margin: auto;

  border: none;
  border-radius: var(--md-sys-shape-corner-extra-large);

  background: var(--md-sys-color-surface-container-high);
  color: var(--md-sys-color-on-surface);

  overflow-y: auto;

  scrollbar-width: thin;
  scrollbar-color: var(--md-sys-color-outline-variant) transparent;
}

.md-dialog::backdrop {
  background: color-mix(in srgb, var(--md-sys-color-scrim) 32%, transparent);
}

/* 弹窗标题 */
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--app-spacing-4);

  margin-bottom: var(--app-spacing-4);
}

.dialog-title {
  margin: 0;

  font-size: var(--md-sys-typescale-headline-small-size);
  font-weight: var(--md-sys-typescale-headline-small-weight);
  line-height: var(--md-sys-typescale-headline-small-line-height);
}

/* 弹窗内容 */
.dialog-content {
  min-width: 0;
}

/* 弹窗操作区域 */
.dialog-actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: var(--app-spacing-2);

  padding-top: var(--app-spacing-6);
}

@media (max-width: 480px) {
  .md-dialog {
    padding: var(--app-spacing-5);
  }
}
</style>
