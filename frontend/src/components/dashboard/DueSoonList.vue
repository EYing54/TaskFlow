<template>
  <section class="due-section">
    <!-- 区域标题 -->
    <header class="section-header">
      <div>
        <h2 class="md-title-large">即将到期</h2>

        <p class="md-body-medium">今天至未来7天内最近的5项未完成任务</p>
      </div>

      <RouterLink to="/tasks" class="md-button md-button--text">
        查看全部任务
      </RouterLink>
    </header>

    <!-- 空任务状态 -->
    <div v-if="tasks.length === 0" class="empty-state md-body-medium">
      近期没有即将到期的任务
    </div>

    <!-- 临期任务列表 -->
    <ul v-else class="due-list">
      <li v-for="task in tasks" :key="task.id">
        <button type="button" class="due-item" @click="emit('detail', task.id)">
          <!-- 日历图标 -->
          <span class="task-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path
                d="M19 3h-1V1h-2v2H8V1H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2Zm0 16H5V9h14v10Zm0-12H5V5h14v2Z"
              />
            </svg>
          </span>

          <!-- 任务信息 -->
          <span class="task-information">
            <span class="task-title md-body-large">
              {{ task.title }}
            </span>

            <span class="task-meta md-body-medium">
              <span>
                {{ task.category || "未分类" }}
              </span>

              <span aria-hidden="true">·</span>

              <span :class="'priority-' + task.priority">
                {{ TASK_PRIORITY_LABELS[task.priority] || "未知优先级" }}
              </span>
            </span>
          </span>

          <!-- 截止日期 -->
          <time
            v-if="task.dueDate"
            class="due-date md-label-medium"
            :datetime="task.dueDate"
          >
            {{ formatDueDate(task.dueDate) }}
          </time>

          <span v-else class="due-date md-label-medium"> 无截止日期 </span>
        </button>
      </li>
    </ul>
  </section>
</template>

<script setup>
import { TASK_PRIORITY_LABELS } from "../../constants/task";

defineProps({
  tasks: {
    type: Array,
    required: true,
  },
});

const emit = defineEmits(["detail"]);

// 日期格式化配置
const dateFormatter = new Intl.DateTimeFormat("zh-CN", {
  month: "long",
  day: "numeric",
});

// 格式化截止日期
const formatDueDate = (value) => {
  if (!value) {
    return "无截止日期";
  }

  const [year, month, day] = value.split("-");

  const date = new Date(Number(year), Number(month) - 1, Number(day));

  return Number.isNaN(date.getTime()) ? value : dateFormatter.format(date);
};
</script>

<style scoped>
.due-section {
  padding: var(--app-spacing-6) 0;
}

/* 区域标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--app-spacing-4);

  margin-bottom: var(--app-spacing-5);
}

.section-header h2 {
  margin: 0;
}

.section-header p {
  margin: var(--app-spacing-2) 0 0;

  color: var(--md-sys-color-on-surface-variant);
}

/* 临期任务列表 */
.due-list {
  margin: 0;
  padding: 0;

  list-style: none;

  border-radius: var(--md-sys-shape-corner-medium);

  background: var(--md-sys-color-surface-container-low);

  overflow: hidden;
}

.due-list li + li {
  border-top: 1px solid var(--md-sys-color-outline-variant);
}

/* 任务列表项 */
.due-item {
  display: flex;
  align-items: center;
  gap: var(--app-spacing-4);

  width: 100%;
  min-height: 72px;

  padding: 12px 16px;

  border: none;

  background: transparent;
  color: var(--md-sys-color-on-surface);

  text-align: left;
  cursor: pointer;
}

.due-item:hover {
  background: color-mix(in srgb, currentColor 8%, transparent);
}

.due-item:active {
  background: color-mix(in srgb, currentColor 12%, transparent);
}

.due-item:focus-visible {
  outline: 2px solid var(--md-sys-color-primary);
  outline-offset: -2px;
}

/* 日历图标 */
.task-icon {
  display: grid;
  place-items: center;

  width: 40px;
  height: 40px;

  flex-shrink: 0;

  border-radius: var(--md-sys-shape-corner-full);

  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

.task-icon svg {
  width: 20px;
  height: 20px;
}

/* 任务信息 */
.task-information {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-1);

  flex: 1;
  min-width: 0;
}

.task-title {
  overflow-wrap: anywhere;
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--app-spacing-2);

  color: var(--md-sys-color-on-surface-variant);

  overflow-wrap: anywhere;
}

/* 优先级 */
.priority-1 {
  color: var(--md-sys-color-error);
}

.priority-2 {
  color: var(--md-sys-color-primary);
}

.priority-3 {
  color: var(--md-sys-color-tertiary);
}

/* 截止日期 */
.due-date {
  flex-shrink: 0;

  color: var(--md-sys-color-on-surface-variant);
}

/* 空数据状态 */
.empty-state {
  display: grid;
  place-items: center;

  min-height: 160px;

  color: var(--md-sys-color-on-surface-variant);

  text-align: center;
}

@media (max-width: 720px) {
  .section-header {
    flex-wrap: wrap;
  }

  .due-item {
    gap: var(--app-spacing-3);
  }
}

@media (max-width: 480px) {
  .due-item {
    display: grid;
    grid-template-columns: 40px minmax(0, 1fr);
  }

  .due-date {
    grid-column: 2;
  }
}
</style>
