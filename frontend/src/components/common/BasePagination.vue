<template>
  <nav class="pagination" aria-label="分页导航">
    <!-- 记录数量及每页数量 -->
    <div class="pagination-info">
      <span class="md-body-small">
        显示 {{ firstRecord }} - {{ lastRecord }} 项， 共 {{ total }} 项
      </span>

      <select
        class="page-size-select"
        :value="pageSize"
        :disabled="disabled"
        aria-label="每页记录数量"
        @change="emit('size-change', Number($event.target.value))"
      >
        <option v-for="size in pageSizes" :key="size" :value="size">
          {{ size }}条/页
        </option>
      </select>
    </div>

    <!-- 页码导航 -->
    <div class="pagination-controls">
      <button
        type="button"
        class="md-button md-button--outlined"
        :disabled="disabled || currentPage <= 1"
        @click="emit('page-change', currentPage - 1)"
      >
        上一页
      </button>

      <button
        v-for="page in visiblePages"
        :key="page"
        type="button"
        class="page-number md-button"
        :class="page === currentPage ? 'md-button--tonal' : 'md-button--text'"
        :aria-current="page === currentPage ? 'page' : undefined"
        :disabled="disabled"
        @click="selectPage(page)"
      >
        {{ page }}
      </button>

      <button
        type="button"
        class="md-button md-button--outlined"
        :disabled="disabled || currentPage >= totalPages"
        @click="emit('page-change', currentPage + 1)"
      >
        下一页
      </button>

      <span class="page-summary md-body-small">
        {{ currentPage }} / {{ totalPages }}
      </span>
    </div>
  </nav>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  currentPage: {
    type: Number,
    required: true,
  },

  totalPages: {
    type: Number,
    required: true,
  },

  pageSize: {
    type: Number,
    required: true,
  },

  total: {
    type: Number,
    required: true,
  },

  firstRecord: {
    type: Number,
    required: true,
  },

  lastRecord: {
    type: Number,
    required: true,
  },

  pageSizes: {
    type: Array,
    default: () => [10, 20, 50],
  },

  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["page-change", "size-change"]);

// 计算可见页码，最多显示5个
const visiblePages = computed(() => {
  const maxVisible = 5;

  let start = Math.max(1, props.currentPage - Math.floor(maxVisible / 2));

  const end = Math.min(props.totalPages, start + maxVisible - 1);

  start = Math.max(1, end - maxVisible + 1);

  const pages = [];

  for (let page = start; page <= end; page++) {
    pages.push(page);
  }

  return pages;
});

// 选择页码
const selectPage = (page) => {
  if (props.disabled || page === props.currentPage) {
    return;
  }

  emit("page-change", page);
};
</script>

<style scoped>
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--app-spacing-4);

  padding-top: var(--app-spacing-6);
}

.pagination-info,
.pagination-controls {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--app-spacing-2);

  color: var(--md-sys-color-on-surface-variant);
}

.page-size-select {
  min-height: 40px;
  padding: 8px 12px;

  border: 1px solid var(--md-sys-color-outline);

  border-radius: var(--md-sys-shape-corner-full);

  background: transparent;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-label-medium-size);

  cursor: pointer;
}

.page-size-select:focus-visible {
  outline: 2px solid var(--md-sys-color-primary);
  outline-offset: 2px;
}

.page-size-select:disabled {
  opacity: var(--md-sys-state-disabled-content-opacity);
  cursor: not-allowed;
}

.pagination-controls .md-button {
  padding: 0 16px;
}

.pagination-controls .page-number {
  min-width: 48px;
  padding: 0 12px;
}

.page-number[aria-current="page"]:not(:disabled) {
  cursor: default;
}

.page-summary {
  white-space: nowrap;
}

@media (max-width: 720px) {
  .pagination {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
