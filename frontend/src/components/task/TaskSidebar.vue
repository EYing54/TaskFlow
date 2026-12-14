<template>
  <nav class="task-navigation" aria-label="任务状态筛选">
    <p class="navigation-heading md-label-medium">任务筛选</p>

    <button
      v-for="item in TASK_STATUS_FILTERS"
      :key="item.value"
      type="button"
      class="navigation-item"
      :class="{ selected: status === item.value }"
      :aria-pressed="status === item.value"
      :disabled="disabled"
      @click="emit('change', item.value)"
    >
      <span>{{ item.label }}</span>

      <span class="navigation-count">
        {{ counts[item.value] ?? 0 }}
      </span>
    </button>
  </nav>
</template>

<script setup>
import { TASK_STATUS_FILTERS } from "../../constants/task";

defineProps({
  status: {
    type: String,
    required: true,
  },

  counts: {
    type: Object,
    required: true,
  },

  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["change"]);
</script>

<style scoped>
.task-navigation {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-1);
}

.navigation-heading {
  margin: 0 0 var(--app-spacing-2);
  padding: 12px 16px;

  color: var(--md-sys-color-on-surface-variant);
}

.navigation-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--app-spacing-3);

  width: 100%;
  min-height: 48px;
  padding: 0 16px;

  border: none;
  border-radius: var(--md-sys-shape-corner-full);

  background: transparent;
  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-label-large-size);
  font-weight: var(--md-sys-typescale-label-large-weight);

  text-align: left;
  cursor: pointer;
}

.navigation-item:hover:not(:disabled) {
  background: color-mix(in srgb, currentColor 8%, transparent);
}

.navigation-item.selected {
  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

.navigation-item.selected:hover:not(:disabled) {
  background: color-mix(
    in srgb,
    var(--md-sys-color-secondary-container),
    currentColor 8%
  );
}

.navigation-item:active:not(:disabled) {
  background: color-mix(in srgb, currentColor 12%, transparent);
}

.navigation-item.selected:active:not(:disabled) {
  background: color-mix(
    in srgb,
    var(--md-sys-color-secondary-container),
    currentColor 12%
  );
}

.navigation-item:disabled {
  opacity: var(--md-sys-state-disabled-content-opacity);
  cursor: not-allowed;
}

.navigation-count {
  font-size: var(--md-sys-typescale-label-medium-size);
  font-variant-numeric: tabular-nums;
}

@media (max-width: 720px) {
  .task-navigation {
    flex-direction: row;
    flex-wrap: wrap;
  }

  .navigation-heading {
    width: 100%;
  }

  .navigation-item {
    width: auto;
  }
}
</style>
