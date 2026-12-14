<template>
  <div class="task-toolbar">
    <!-- 搜索与新建任务 -->
    <div class="toolbar-main">
      <div class="search-container">
        <svg
          class="search-icon"
          viewBox="0 0 24 24"
          fill="currentColor"
          aria-hidden="true"
        >
          <path
            d="M15.5 14h-.79l-.28-.27A6.47 6.47 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19Zm-6 0A4.5 4.5 0 1 1 14 9.5 4.5 4.5 0 0 1 9.5 14Z"
          />
        </svg>

        <input
          v-model="keyword"
          type="search"
          placeholder="搜索任务"
          aria-label="搜索任务"
          maxlength="100"
          :disabled="mutating"
          @input="emit('search')"
        />
      </div>

      <button
        type="button"
        class="md-button md-button--filled create-button"
        :disabled="busy"
        @click="emit('toggle-form')"
      >
        <svg
          v-if="!formOpen"
          viewBox="0 0 24 24"
          fill="currentColor"
          aria-hidden="true"
        >
          <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6Z" />
        </svg>

        {{ formOpen ? "收起表单" : "新建任务" }}
      </button>
    </div>

    <!-- 组合筛选 -->
    <div class="filter-bar">
      <select
        v-model="priority"
        class="md-field__control filter-select"
        aria-label="筛选任务优先级"
        :disabled="mutating"
        @change="emit('filter')"
      >
        <option value="">全部优先级</option>

        <option
          v-for="(label, value) in TASK_PRIORITY_LABELS"
          :key="value"
          :value="value"
        >
          {{ label }}
        </option>
      </select>

      <input
        v-model="category"
        type="text"
        class="md-field__control category-input"
        placeholder="按分类筛选"
        aria-label="筛选任务分类"
        maxlength="30"
        :disabled="mutating"
        @input="emit('search')"
      />

      <button
        type="button"
        class="md-button md-button--text"
        :disabled="mutating || !hasFilters"
        @click="emit('reset')"
      >
        重置筛选
      </button>
    </div>
  </div>
</template>

<script setup>
import { TASK_PRIORITY_LABELS } from "../../constants/task";

// 双向绑定查询条件
const keyword = defineModel("keyword", {
  type: String,
  required: true,
});

const priority = defineModel("priority", {
  type: String,
  required: true,
});

const category = defineModel("category", {
  type: String,
  required: true,
});

defineProps({
  busy: {
    type: Boolean,
    default: false,
  },

  mutating: {
    type: Boolean,
    default: false,
  },

  formOpen: {
    type: Boolean,
    default: false,
  },

  hasFilters: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["search", "filter", "reset", "toggle-form"]);
</script>

<style scoped>
.task-toolbar {
  margin-bottom: var(--app-spacing-8);
}

.toolbar-main {
  display: flex;
  align-items: center;
  gap: var(--app-spacing-4);

  margin-bottom: var(--app-spacing-4);
}

/* MD3风格搜索栏 */
.search-container {
  display: flex;
  align-items: center;
  gap: var(--app-spacing-4);

  flex: 1;
  min-width: 0;
  min-height: 56px;
  padding: 0 20px;

  border-radius: var(--md-sys-shape-corner-full);

  background: var(--md-sys-color-surface-container-high);
  color: var(--md-sys-color-on-surface-variant);
}

.search-container:focus-within {
  outline: 2px solid var(--md-sys-color-primary);
  outline-offset: 2px;
}

.search-icon {
  width: 24px;
  height: 24px;
  flex-shrink: 0;
}

.search-container input {
  width: 100%;
  min-width: 0;
  padding: 16px 0;

  border: none;
  outline: none;
  background: transparent;

  color: var(--md-sys-color-on-surface);

  font-size: var(--md-sys-typescale-body-large-size);
}

.search-container input:disabled {
  opacity: var(--md-sys-state-disabled-content-opacity);
  cursor: not-allowed;
}

.search-container input::placeholder {
  color: var(--md-sys-color-on-surface-variant);
}

.create-button {
  flex-shrink: 0;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--app-spacing-3);
}

.filter-select,
.category-input {
  width: auto;
  min-height: 48px;
  padding: 10px 14px;

  font-size: var(--md-sys-typescale-body-medium-size);
}

.category-input {
  width: 160px;
}

@media (max-width: 720px) {
  .toolbar-main {
    flex-wrap: wrap;
  }

  .search-container {
    flex-basis: 100%;
  }

  .category-input {
    flex: 1;
    min-width: 120px;
  }
}
</style>
