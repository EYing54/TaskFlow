<template>
  <BaseDialog :title="title" @close="handleClose">
    <p class="confirm-message md-body-medium">
      {{ message }}
    </p>

    <template #actions="{ close }">
      <button
        type="button"
        class="md-button md-button--text"
        autofocus
        @click="close"
      >
        {{ cancelText }}
      </button>

      <button
        type="button"
        class="md-button md-button--filled"
        :class="{ 'md-button--danger': danger }"
        @click="confirm(close)"
      >
        {{ confirmText }}
      </button>
    </template>
  </BaseDialog>
</template>

<script setup>
import BaseDialog from "./BaseDialog.vue";

defineProps({
  title: {
    type: String,
    default: "确认操作",
  },

  message: {
    type: String,
    required: true,
  },

  confirmText: {
    type: String,
    default: "确认",
  },

  cancelText: {
    type: String,
    default: "取消",
  },

  danger: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["confirm", "cancel"]);

let confirmed = false;

// 确认操作
const confirm = (close) => {
  confirmed = true;

  close();
};

// 根据弹窗关闭原因发送事件
const handleClose = () => {
  if (confirmed) {
    emit("confirm");
  } else {
    emit("cancel");
  }
};
</script>

<style scoped>
.confirm-message {
  margin: 0;

  color: var(--md-sys-color-on-surface-variant);

  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
</style>
