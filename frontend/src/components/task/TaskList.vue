<template>
  <section class="task-list" aria-label="任务列表">
    <!-- 列表标题 -->
    <div class="list-heading md-label-medium">
      <span>任务</span>
      <span>操作 / 状态 / 截止日期</span>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="feedback" role="status">
      <progress class="loading-progress" aria-label="正在加载任务"></progress>

      <p>正在加载任务...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="errorMessage" class="feedback" role="alert">
      <p>{{ errorMessage }}</p>

      <button
        type="button"
        class="md-button md-button--outlined"
        @click="emit('retry')"
      >
        重新加载
      </button>
    </div>

    <!-- 空列表 -->
    <div v-else-if="tasks.length === 0" class="feedback">
      暂无符合条件的任务
    </div>

    <!-- 任务列表 -->
    <div v-else>
      <article v-for="task in tasks" :key="task.id" class="task-row">
        <!-- 任务完成按钮 -->
        <button
          type="button"
          class="md-icon-button completion-button"
          :disabled="busy"
          :aria-pressed="task.status === TASK_STATUS.DONE"
          :aria-label="
            task.status === TASK_STATUS.DONE ? '恢复待办' : '完成任务'
          "
          @click="toggleCompletion(task)"
        >
          <span
            class="completion-indicator"
            :class="{
              completed: task.status === TASK_STATUS.DONE,
            }"
          >
            {{ task.status === TASK_STATUS.DONE ? "✓" : "" }}
          </span>
        </button>

        <!-- 任务信息 -->
        <div class="task-info">
          <h3
            class="task-title md-title-medium"
            :class="{
              done: task.status === TASK_STATUS.DONE,
            }"
          >
            <button
              type="button"
              class="task-title-button"
              :disabled="busy"
              @click="emit('detail', task.id)"
            >
              {{ task.title }}
            </button>
          </h3>

          <p v-if="task.description" class="task-description md-body-medium">
            {{ task.description }}
          </p>

          <div class="task-meta md-body-small">
            <span>{{ task.category || "未分类" }}</span>

            <span aria-hidden="true">·</span>

            <span :class="'priority-' + task.priority">
              {{ TASK_PRIORITY_LABELS[task.priority] || "未知优先级" }}
            </span>
          </div>
        </div>

        <!-- 任务操作 -->
        <div class="task-side">
          <div class="task-actions">
            <button
              type="button"
              class="md-button md-button--text"
              :disabled="busy"
              @click="emit('detail', task.id)"
            >
              详情
            </button>

            <button
              type="button"
              class="md-button md-button--text"
              :disabled="busy"
              @click="emit('edit', task)"
            >
              编辑
            </button>

            <button
              type="button"
              class="md-button md-button--text md-button--danger"
              :disabled="busy"
              @click="emit('delete', task)"
            >
              {{ deletingTaskId === task.id ? "删除中..." : "删除" }}
            </button>
          </div>

          <!-- 状态选择 -->
          <select
            class="status-select"
            :class="'status-' + task.status"
            :value="task.status"
            :disabled="busy"
            aria-label="任务状态"
            @change="
              emit('status-change', task.id, Number($event.target.value))
            "
          >
            <option
              v-for="(label, value) in TASK_STATUS_LABELS"
              :key="value"
              :value="Number(value)"
            >
              {{ label }}
            </option>
          </select>

          <!-- 截止日期 -->
          <time
            v-if="task.dueDate"
            class="due-date md-body-small"
            :datetime="task.dueDate"
          >
            {{ task.dueDate }}
          </time>

          <span v-else class="due-date md-body-small"> 无截止日期 </span>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import {
  TASK_STATUS,
  TASK_STATUS_LABELS,
  TASK_PRIORITY_LABELS,
} from "../../constants/task";

defineProps({
  tasks: {
    type: Array,
    required: true,
  },

  loading: {
    type: Boolean,
    default: false,
  },

  busy: {
    type: Boolean,
    default: false,
  },

  errorMessage: {
    type: String,
    default: "",
  },

  deletingTaskId: {
    type: [Number, String],
    default: null,
  },
});

const emit = defineEmits([
  "detail",
  "edit",
  "delete",
  "retry",
  "status-change",
]);

// 完成任务或恢复待办
const toggleCompletion = (task) => {
  const status =
    task.status === TASK_STATUS.DONE ? TASK_STATUS.TODO : TASK_STATUS.DONE;

  emit("status-change", task.id, status);
};
</script>

<style scoped>
.list-heading {
  display: flex;
  justify-content: space-between;

  padding: 0 4px 16px;

  border-bottom: 1px solid var(--md-sys-color-outline-variant);

  color: var(--md-sys-color-on-surface-variant);
}

/* 任务行 */
.task-row {
  display: flex;
  align-items: flex-start;
  gap: var(--app-spacing-3);

  padding: 20px 0;

  border-bottom: 1px solid var(--md-sys-color-outline-variant);
}

/* 完成按钮 */
.completion-button {
  margin-top: -4px;
}

.completion-indicator {
  display: grid;
  place-items: center;

  width: 22px;
  height: 22px;

  border: 2px solid var(--md-sys-color-outline);

  border-radius: 50%;

  font-size: 14px;
}

.completion-indicator.completed {
  border-color: var(--md-sys-color-primary);

  background: var(--md-sys-color-primary);
  color: var(--md-sys-color-on-primary);
}

/* 任务信息 */
.task-info {
  flex: 1;
  min-width: 0;

  padding-top: 8px;
}

.task-title {
  margin: 0 0 8px;
}

.task-title.done {
  color: var(--md-sys-color-on-surface-variant);
  text-decoration: line-through;
}

.task-title-button {
  padding: 0;

  border: none;
  background: transparent;
  color: inherit;

  font: inherit;
  text-align: left;
  text-decoration: inherit;

  overflow-wrap: anywhere;
  cursor: pointer;
}

.task-title-button:hover:not(:disabled) {
  color: var(--md-sys-color-primary);
}

.task-title-button:disabled {
  cursor: not-allowed;
}

.task-description {
  margin: 0 0 12px;

  color: var(--md-sys-color-on-surface-variant);

  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--app-spacing-2);

  color: var(--md-sys-color-on-surface-variant);
}

.priority-1 {
  color: var(--md-sys-color-error);
}

.priority-2 {
  color: var(--md-sys-color-primary);
}

.priority-3 {
  color: var(--md-sys-color-tertiary);
}

/* 任务操作 */
.task-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--app-spacing-2);

  flex-shrink: 0;
}

.task-actions {
  display: flex;
  align-items: center;
}

.task-actions .md-button {
  padding: 0 12px;
}

/* 状态选择 */
.status-select {
  min-height: 40px;
  padding: 8px 14px;

  border: 1px solid var(--md-sys-color-outline-variant);

  border-radius: var(--md-sys-shape-corner-full);

  background: var(--md-sys-color-surface);

  font-size: var(--md-sys-typescale-label-medium-size);

  cursor: pointer;
}

.status-select:focus-visible {
  outline: 2px solid var(--md-sys-color-primary);
  outline-offset: 2px;
}

.status-select:disabled {
  opacity: var(--md-sys-state-disabled-content-opacity);
  cursor: not-allowed;
}

.status-0 {
  color: var(--md-sys-color-on-surface-variant);
}

.status-1 {
  background: var(--md-sys-color-tertiary-container);
  color: var(--md-sys-color-on-tertiary-container);
}

.status-2 {
  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

.due-date {
  color: var(--md-sys-color-on-surface-variant);
}

/* 反馈状态 */
.feedback {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--app-spacing-4);

  padding: 64px 16px;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
  text-align: center;
}

.feedback p {
  margin: 0;
}

.loading-progress {
  width: 160px;

  accent-color: var(--md-sys-color-primary);
}

@media (max-width: 720px) {
  .task-row {
    display: grid;
    grid-template-columns: 48px minmax(0, 1fr);
    gap: var(--app-spacing-2);
  }

  .task-side {
    grid-column: 2;

    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
  }

  .task-actions {
    flex-wrap: wrap;
  }

  .list-heading span:last-child {
    display: none;
  }
}
</style>
