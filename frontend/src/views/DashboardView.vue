<template>
  <div class="dashboard-page">
    <div class="content-inner">
      <!-- 页面标题 -->
      <header class="page-header">
        <div>
          <h1 class="md-headline-large">统计看板</h1>

          <p class="page-description md-body-medium">查看任务分布与完成进度</p>
        </div>

        <button
          type="button"
          class="md-button md-button--outlined"
          :disabled="loading"
          @click="loadStatistics"
        >
          <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
            <path
              d="M17.65 6.35A7.95 7.95 0 0 0 12 4a8 8 0 1 0 7.93 9h-2.02A6 6 0 1 1 12 6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35Z"
            />
          </svg>

          {{ loading ? "刷新中..." : "刷新数据" }}
        </button>
      </header>

      <!-- 加载状态 -->
      <div v-if="loading" class="feedback" role="status">
        <progress
          class="loading-progress"
          aria-label="正在加载统计数据"
        ></progress>

        <p class="md-body-medium">正在加载统计数据...</p>
      </div>

      <!-- 加载失败 -->
      <div v-else-if="errorMessage" class="feedback" role="alert">
        <h2 class="md-title-large">统计数据加载失败</h2>

        <p class="md-body-medium">
          {{ errorMessage }}
        </p>

        <button
          type="button"
          class="md-button md-button--filled"
          @click="loadStatistics"
        >
          重新加载
        </button>
      </div>

      <!-- 统计看板内容 -->
      <div v-else-if="overview" class="dashboard-content">
        <!-- 任务概览 -->
        <DashboardOverview :overview="overview" />

        <!-- 图表区域 -->
        <div class="charts-grid">
          <PriorityChart :distribution="overview.priorityDist" />

          <CategoryChart :distribution="overview.categoryDist" />
        </div>

        <!-- 临期任务 -->
        <DueSoonList :tasks="overview.dueSoon" @detail="openTaskDetail" />
      </div>
    </div>

    <!-- 任务详情 -->
    <TaskDetail
      v-if="detailTaskId !== null"
      :task-id="detailTaskId"
      @close="detailTaskId = null"
    />
  </div>
</template>

<script setup>
import { ref } from "vue";

import DashboardOverview from "../components/dashboard/DashboardOverview.vue";
import PriorityChart from "../components/dashboard/PriorityChart.vue";
import CategoryChart from "../components/dashboard/CategoryChart.vue";
import DueSoonList from "../components/dashboard/DueSoonList.vue";

import TaskDetail from "../components/task/TaskDetail.vue";

import { useStatistics } from "../composables/useStatistics";

const { overview, loading, errorMessage, loadStatistics } = useStatistics();

// 任务详情状态
const detailTaskId = ref(null);

// 打开任务详情
const openTaskDetail = (taskId) => {
  detailTaskId.value = taskId;
};
</script>

<style scoped>
/* 统计看板页面 */
.dashboard-page {
  min-height: 100%;

  background: var(--md-sys-color-surface);
  color: var(--md-sys-color-on-surface);
}

/* 页面内容区域 */
.content-inner {
  max-width: var(--app-layout-content-width);

  margin: 0 auto;
  padding: 48px 48px 80px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--app-spacing-4);

  margin-bottom: var(--app-spacing-8);
}

.page-header h1 {
  margin: 0 0 var(--app-spacing-2);
}

.page-description {
  margin: 0;

  color: var(--md-sys-color-on-surface-variant);
}

/* 统计看板内容 */
.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-6);
}

/* 图表布局 */
.charts-grid {
  display: grid;

  grid-template-columns:
    minmax(0, 1fr)
    minmax(0, 1fr);

  gap: var(--app-spacing-6);
}

/* 加载与错误状态 */
.feedback {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--app-spacing-4);

  padding: 80px 24px;

  color: var(--md-sys-color-on-surface-variant);

  text-align: center;
}

.feedback h2,
.feedback p {
  margin: 0;
}

.feedback h2 {
  color: var(--md-sys-color-on-surface);
}

.loading-progress {
  width: 160px;

  accent-color: var(--md-sys-color-primary);
}

/* 中等宽度布局 */
@media (max-width: 1100px) {
  .content-inner {
    padding: 32px 24px 64px;
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }
}

/* 紧凑宽度布局 */
@media (max-width: 720px) {
  .content-inner {
    padding: 24px 16px 48px;
  }

  .page-header {
    flex-wrap: wrap;
  }

  .page-header h1 {
    font-size: var(--md-sys-typescale-headline-medium-size);
    line-height: var(--md-sys-typescale-headline-medium-line-height);
  }
}
</style>
