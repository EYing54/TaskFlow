<template>
  <BaseDialog title="任务详情" @close="emit('close')">
    <!-- 加载状态 -->
    <div v-if="loading" class="feedback" role="status">
      <progress
        class="loading-progress"
        aria-label="正在加载任务详情"
      ></progress>

      <p class="md-body-medium">正在加载任务详情...</p>
    </div>

    <!-- 查询失败 -->
    <div v-else-if="errorMessage" class="feedback" role="alert">
      <p class="md-body-medium">
        {{ errorMessage }}
      </p>

      <button
        type="button"
        class="md-button md-button--outlined"
        @click="loadTask"
      >
        重新加载
      </button>
    </div>

    <!-- 任务详情 -->
    <div v-else-if="task" class="detail-content">
      <h3 class="task-title md-title-large">
        {{ task.title }}
      </h3>

      <!-- 任务描述 -->
      <section class="description-section">
        <h4 class="section-label md-label-medium">任务描述</h4>

        <p class="task-description md-body-medium">
          {{ task.description || "暂无任务描述" }}
        </p>
      </section>

      <hr class="md-divider" />

      <!-- 任务属性 -->
      <dl class="detail-grid">
        <div class="detail-item">
          <dt>任务状态</dt>

          <dd>
            <span class="status-badge" :class="'status-' + task.status">
              {{ TASK_STATUS_LABELS[task.status] || "未知状态" }}
            </span>
          </dd>
        </div>

        <div class="detail-item">
          <dt>优先级</dt>

          <dd :class="'priority-' + task.priority">
            {{ TASK_PRIORITY_LABELS[task.priority] || "未知优先级" }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>任务分类</dt>

          <dd>
            {{ task.category || "未分类" }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>截止日期</dt>

          <dd>
            <time v-if="task.dueDate" :datetime="task.dueDate">
              {{ task.dueDate }}
            </time>

            <span v-else>无截止日期</span>
          </dd>
        </div>

        <div class="detail-item">
          <dt>任务来源</dt>

          <dd>
            {{ TASK_SOURCE_LABELS[task.source] || "未知来源" }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>任务编号</dt>

          <dd>{{ task.id }}</dd>
        </div>

        <div class="detail-item">
          <dt>创建时间</dt>

          <dd>
            {{ formatDateTime(task.createTime) }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>更新时间</dt>

          <dd>
            {{ formatDateTime(task.updateTime) }}
          </dd>
        </div>
      </dl>
    </div>
  </BaseDialog>
</template>

<script setup>
import { ref, watch, onBeforeUnmount } from "vue";

import BaseDialog from "../common/BaseDialog.vue";

import { getTaskDetail } from "../../api/task";

import {
  TASK_STATUS_LABELS,
  TASK_PRIORITY_LABELS,
  TASK_SOURCE_LABELS,
} from "../../constants/task";

const props = defineProps({
  taskId: {
    type: [Number, String],
    required: true,
  },
});

const emit = defineEmits(["close"]);

// 页面状态
const task = ref(null);
const loading = ref(true);
const errorMessage = ref("");

// 请求版本控制
let requestVersion = 0;
let disposed = false;

// 格式化日期时间
const formatDateTime = (value) => {
  if (!value) {
    return "暂无记录";
  }

  return String(value).replace("T", " ").slice(0, 19);
};

// 查询任务详情
const loadTask = async () => {
  if (disposed) {
    return;
  }

  const version = ++requestVersion;

  loading.value = true;
  errorMessage.value = "";
  task.value = null;

  try {
    const response = await getTaskDetail(props.taskId);

    // 忽略已经失效的请求
    if (disposed || version !== requestVersion) {
      return;
    }

    task.value = response.data;
  } catch (error) {
    if (disposed || version !== requestVersion) {
      return;
    }

    errorMessage.value = error.response?.data?.message || "任务详情加载失败";
  } finally {
    if (!disposed && version === requestVersion) {
      loading.value = false;
    }
  }
};

// 首次加载及任务编号变化时重新查询
watch(() => props.taskId, loadTask, {
  immediate: true,
});

// 组件卸载时使未完成的请求失效
onBeforeUnmount(() => {
  disposed = true;
  requestVersion++;
});
</script>

<style scoped>
.detail-content {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-6);
}

/* 任务标题 */
.task-title {
  margin: 0;

  color: var(--md-sys-color-on-surface);

  overflow-wrap: anywhere;
}

/* 任务描述 */
.description-section {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-2);
}

.section-label {
  margin: 0;

  color: var(--md-sys-color-on-surface-variant);
}

.task-description {
  margin: 0;

  color: var(--md-sys-color-on-surface);

  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

/* 任务属性 */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--app-spacing-6);

  margin: 0;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-2);

  min-width: 0;
}

.detail-item dt {
  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-label-medium-size);
  font-weight: var(--md-sys-typescale-label-medium-weight);
  line-height: var(--md-sys-typescale-label-medium-line-height);
}

.detail-item dd {
  margin: 0;

  font-size: var(--md-sys-typescale-body-medium-size);
  line-height: var(--md-sys-typescale-body-medium-line-height);

  overflow-wrap: anywhere;
}

/* 任务状态 */
.status-badge {
  display: inline-flex;
  align-items: center;

  min-height: 28px;
  padding: 4px 12px;

  border-radius: var(--md-sys-shape-corner-full);

  font-size: var(--md-sys-typescale-label-medium-size);
  font-weight: var(--md-sys-typescale-label-medium-weight);

  background: var(--md-sys-color-surface-container-highest);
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

/* 优先级颜色 */
.priority-1 {
  color: var(--md-sys-color-error);
}

.priority-2 {
  color: var(--md-sys-color-primary);
}

.priority-3 {
  color: var(--md-sys-color-tertiary);
}

/* 加载与错误状态 */
.feedback {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--app-spacing-4);

  padding: 48px 16px;

  color: var(--md-sys-color-on-surface-variant);

  text-align: center;
}

.feedback p {
  margin: 0;
}

.loading-progress {
  width: 160px;

  accent-color: var(--md-sys-color-primary);
}

@media (max-width: 480px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: var(--app-spacing-4);
  }
}
</style>
