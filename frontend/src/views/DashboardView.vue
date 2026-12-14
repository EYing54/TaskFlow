<template>
  <div class="dashboard-workspace">
    <!-- 左侧导航栏 -->
    <aside class="sidebar">
      <WorkspaceNavigation />

      <UserMenu />
    </aside>

    <!-- 统计看板 -->
    <main class="main-content">
      <div class="content-inner">
        <header class="page-header">
          <div>
            <h1>统计看板</h1>
            <p>查看任务分布与完成进度</p>
          </div>

          <button
            type="button"
            class="outlined-button"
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
          <progress class="loading-progress"></progress>
          <p>正在加载统计数据...</p>
        </div>

        <!-- 请求失败 -->
        <div v-else-if="errorMessage" class="feedback" role="alert">
          <h2>统计数据加载失败</h2>

          <p>{{ errorMessage }}</p>

          <button type="button" class="filled-button" @click="loadStatistics">
            重新加载
          </button>
        </div>

        <div v-else-if="overview" class="dashboard-content">
          <!-- 任务概览 -->
          <section class="overview-card">
            <h2>任务概览</h2>

            <dl class="metrics">
              <div v-for="metric in metrics" :key="metric.label" class="metric">
                <dt>{{ metric.label }}</dt>
                <dd>{{ metric.value }}</dd>
              </div>
            </dl>

            <div class="completion-section">
              <div class="completion-heading">
                <span>任务完成率</span>

                <strong> {{ overview.rate }}% </strong>
              </div>

              <progress
                class="completion-progress"
                :value="overview.rate"
                max="100"
                aria-label="任务完成率"
              ></progress>

              <p class="supporting-text">
                已完成 {{ overview.done }} 项任务， 共 {{ overview.total }} 项
              </p>
            </div>
          </section>

          <!-- 数据可视化 -->
          <div class="charts-grid">
            <!-- 优先级分布 -->
            <section class="chart-card">
              <header class="section-header">
                <h2>优先级分布</h2>
                <p>全部任务的优先级构成</p>
              </header>

              <template v-if="hasPriorityData">
                <DashboardChart
                  :option="priorityOption"
                  :height="250"
                  label="任务优先级分布环形图"
                />

                <div class="priority-legend">
                  <div
                    v-for="item in priorityData"
                    :key="item.name"
                    class="legend-item"
                  >
                    <span
                      class="legend-dot"
                      :style="{
                        backgroundColor: item.itemStyle.color,
                      }"
                    ></span>

                    <span class="legend-label">
                      {{ item.name }}
                    </span>

                    <span class="legend-value">
                      {{ item.value }}
                    </span>
                  </div>
                </div>
              </template>

              <div v-else class="empty-chart">暂无优先级统计数据</div>
            </section>

            <!-- 分类分布 -->
            <section class="chart-card">
              <header class="section-header">
                <h2>分类分布</h2>
                <p>不同任务分类的数量</p>
              </header>

              <template v-if="overview.categoryDist.length > 0">
                <div class="category-chart-wrapper">
                  <DashboardChart
                    :option="categoryOption"
                    :height="categoryChartHeight"
                    label="任务分类分布柱状图"
                  />
                </div>

                <details class="category-details">
                  <summary>查看完整分类数据</summary>

                  <ul>
                    <li
                      v-for="item in overview.categoryDist"
                      :key="item.category"
                    >
                      <span>{{ item.category }}</span>
                      <span>{{ item.cnt }}项</span>
                    </li>
                  </ul>
                </details>
              </template>

              <div v-else class="empty-chart">暂无分类统计数据</div>
            </section>
          </div>

          <!-- 即将到期 -->
          <section class="due-section">
            <header class="section-header due-header">
              <div>
                <h2>即将到期</h2>
                <p>今天至未来7天内最近的5项未完成任务</p>
              </div>

              <RouterLink to="/tasks" class="text-button">
                查看全部任务
              </RouterLink>
            </header>

            <div v-if="overview.dueSoon.length === 0" class="empty-list">
              近期没有即将到期的任务
            </div>

            <div v-else class="due-list">
              <button
                v-for="task in overview.dueSoon"
                :key="task.id"
                type="button"
                class="due-item"
                @click="openTaskDetail(task.id)"
              >
                <span class="task-icon" aria-hidden="true">
                  <svg viewBox="0 0 24 24" fill="currentColor">
                    <path
                      d="M19 3h-1V1h-2v2H8V1H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2Zm0 16H5V9h14v10Zm0-12H5V5h14v2Z"
                    />
                  </svg>
                </span>

                <span class="task-information">
                  <span class="task-title">
                    {{ task.title }}
                  </span>

                  <span class="task-supporting-text">
                    {{ task.category || "未分类" }}
                    ·
                    {{ priorityLabels[task.priority] || "未知优先级" }}
                  </span>
                </span>

                <time class="due-date" :datetime="task.dueDate">
                  {{ formatDueDate(task.dueDate) }}
                </time>
              </button>
            </div>
          </section>
        </div>
      </div>
    </main>

    <!-- 任务详情 -->
    <TaskDetail
      v-if="detailTaskId !== null"
      :task-id="detailTaskId"
      @close="detailTaskId = null"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";

import { getStatisticsOverview } from "../api/statistics";

import WorkspaceNavigation from "../components/WorkspaceNavigation.vue";
import DashboardChart from "../components/DashboardChart.vue";
import UserMenu from "../components/UserMenu.vue";
import TaskDetail from "../components/TaskDetail.vue";

// 页面状态
const overview = ref(null);
const loading = ref(true);
const errorMessage = ref("");
const detailTaskId = ref(null);

let disposed = false;

// 获取MD3设计令牌的实际颜色
const getThemeColor = (name) => {
  return getComputedStyle(document.documentElement)
    .getPropertyValue(name)
    .trim();
};

const colors = {
  primary: getThemeColor("--md-sys-color-primary"),
  secondary: getThemeColor("--md-sys-color-secondary"),
  tertiary: getThemeColor("--md-sys-color-tertiary"),
  surface: getThemeColor("--md-sys-color-surface"),
  onSurface: getThemeColor("--md-sys-color-on-surface"),
  onSurfaceVariant: getThemeColor("--md-sys-color-on-surface-variant"),
  outlineVariant: getThemeColor("--md-sys-color-outline-variant"),
  error: getThemeColor("--md-sys-color-error"),
};

const priorityLabels = {
  1: "高优先级",
  2: "中优先级",
  3: "低优先级",
};

const priorityColors = {
  1: colors.error,
  2: colors.primary,
  3: colors.tertiary,
};

// 核心任务指标
const metrics = computed(() => [
  {
    label: "任务总数",
    value: overview.value?.total ?? 0,
  },
  {
    label: "待办任务",
    value: overview.value?.todo ?? 0,
  },
  {
    label: "进行中",
    value: overview.value?.inProgress ?? 0,
  },
  {
    label: "已完成",
    value: overview.value?.done ?? 0,
  },
]);

// 优先级图表数据
const priorityData = computed(() => {
  return (overview.value?.priorityDist ?? []).map((item) => ({
    name: priorityLabels[item.priority],
    value: item.cnt,

    itemStyle: {
      color: priorityColors[item.priority],
    },
  }));
});

// 判断优先级统计是否为空
const hasPriorityData = computed(() => {
  return priorityData.value.some((item) => item.value > 0);
});

// 遵循系统减少动态效果设置
const enableAnimation = !window.matchMedia("(prefers-reduced-motion: reduce)")
  .matches;

// 优先级环形图
const priorityOption = computed(() => ({
  animation: enableAnimation,

  tooltip: {
    trigger: "item",
    renderMode: "richText",
    formatter: "{b}：{c}项（{d}%）",
  },

  series: [
    {
      name: "优先级",
      type: "pie",
      radius: ["58%", "85%"],
      center: ["50%", "50%"],

      avoidLabelOverlap: true,
      minAngle: 0,

      itemStyle: {
        borderRadius: 4,
        borderWidth: 3,
        borderColor: colors.surface,
      },

      label: {
        show: false,
      },

      labelLine: {
        show: false,
      },

      emphasis: {
        scale: true,
        scaleSize: 5,
      },

      data: priorityData.value,
    },
  ],
}));

// 分类图表数据
const categoryData = computed(() => {
  return overview.value?.categoryDist ?? [];
});

// 根据分类数量计算图表高度
const categoryChartHeight = computed(() => {
  return Math.max(250, categoryData.value.length * 40 + 48);
});

// 分类柱状图
const categoryOption = computed(() => ({
  animation: enableAnimation,

  tooltip: {
    trigger: "axis",
    renderMode: "richText",

    axisPointer: {
      type: "shadow",
    },
  },

  grid: {
    top: 16,
    left: 110,
    right: 36,
    bottom: 36,
  },

  xAxis: {
    type: "value",
    minInterval: 1,

    axisLabel: {
      color: colors.onSurfaceVariant,
    },

    splitLine: {
      lineStyle: {
        color: colors.outlineVariant,
      },
    },
  },

  yAxis: {
    type: "category",
    inverse: true,

    data: categoryData.value.map((item) => item.category),

    axisLine: {
      show: false,
    },

    axisTick: {
      show: false,
    },

    axisLabel: {
      color: colors.onSurfaceVariant,
      width: 90,
      overflow: "truncate",
    },
  },

  series: [
    {
      name: "任务数量",
      type: "bar",

      barMaxWidth: 24,

      itemStyle: {
        color: colors.primary,
        borderRadius: [0, 12, 12, 0],
      },

      label: {
        show: true,
        position: "right",
        color: colors.onSurface,
      },

      data: categoryData.value.map((item) => item.cnt),
    },
  ],
}));

// 加载统计看板数据
const loadStatistics = async () => {
  if (disposed) {
    return;
  }

  loading.value = true;
  errorMessage.value = "";

  try {
    const response = await getStatisticsOverview();

    if (disposed) {
      return;
    }

    overview.value = response.data;
  } catch (error) {
    if (disposed) {
      return;
    }

    errorMessage.value =
      error.response?.data?.message || "无法获取统计数据，请稍后重试";
  } finally {
    if (!disposed) {
      loading.value = false;
    }
  }
};

// 格式化截止日期
const formatDueDate = (value) => {
  if (!value) {
    return "无截止日期";
  }

  const [year, month, day] = value.split("-");

  const date = new Date(Number(year), Number(month) - 1, Number(day));

  return new Intl.DateTimeFormat("zh-CN", {
    month: "long",
    day: "numeric",
  }).format(date);
};

// 打开任务详情
const openTaskDetail = (taskId) => {
  detailTaskId.value = taskId;
};

onMounted(loadStatistics);

onBeforeUnmount(() => {
  disposed = true;
});
</script>

<style scoped>
/* 工作区布局 */
.dashboard-workspace {
  display: flex;
  height: 100vh;
  height: 100dvh;
  overflow: hidden;

  background: var(--md-sys-color-surface);
  color: var(--md-sys-color-on-surface);
}

/* Navigation Drawer */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;

  width: 236px;
  height: 100%;
  flex-shrink: 0;

  padding: 24px 14px;

  background: var(--md-sys-color-surface-container-low);

  border-right: 1px solid var(--md-sys-color-outline-variant);

  overflow-y: auto;
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  min-width: 0;
  min-height: 0;

  overflow-y: auto;
  overscroll-behavior: contain;
}

.content-inner {
  max-width: 1180px;
  margin: 0 auto;
  padding: 48px 48px 80px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;

  margin-bottom: 32px;
}

.page-header h1 {
  margin: 0 0 8px;

  font-size: var(--md-sys-typescale-headline-large-size);
  font-weight: 400;
  line-height: 40px;
}

.page-header p {
  margin: 0;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
  line-height: 20px;
}

/* MD3按钮 */
.outlined-button,
.filled-button,
.text-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  min-height: 40px;
  padding: 0 24px;

  border-radius: var(--md-sys-shape-corner-full);

  font-size: var(--md-sys-typescale-label-large-size);
  font-weight: 500;

  text-decoration: none;
  white-space: nowrap;

  cursor: pointer;
}

.outlined-button {
  background: transparent;

  color: var(--md-sys-color-primary);

  border: 1px solid var(--md-sys-color-outline);
}

.outlined-button svg {
  width: 18px;
  height: 18px;
}

.filled-button {
  border: none;

  background: var(--md-sys-color-primary);
  color: var(--md-sys-color-on-primary);
}

.text-button {
  padding: 0 12px;

  border: none;
  background: transparent;

  color: var(--md-sys-color-primary);
}

.outlined-button:hover:not(:disabled),
.text-button:hover {
  background: color-mix(in srgb, var(--md-sys-color-primary) 8%, transparent);
}

.filled-button:hover {
  background: color-mix(
    in srgb,
    var(--md-sys-color-primary),
    var(--md-sys-color-on-primary) 8%
  );
}

.outlined-button:disabled {
  opacity: 0.38;
  cursor: not-allowed;
}

/* 统计看板内容 */
.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* Filled Card：任务概览 */
.overview-card {
  padding: 24px;

  border-radius: var(--md-sys-shape-corner-medium);

  background: var(--md-sys-color-surface-container);
}

.overview-card h2,
.section-header h2 {
  margin: 0;

  font-size: var(--md-sys-typescale-title-large-size);
  font-weight: 400;
  line-height: 28px;
}

/* 数值指标 */
.metrics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));

  margin: 28px 0;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 8px;

  min-width: 0;
  padding: 0 24px;

  border-right: 1px solid var(--md-sys-color-outline-variant);
}

.metric:first-child {
  padding-left: 0;
}

.metric:last-child {
  border-right: none;
}

.metric dt {
  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
}

.metric dd {
  margin: 0;

  color: var(--md-sys-color-on-surface);

  font-size: var(--md-sys-typescale-display-small-size);
  font-weight: 400;
  line-height: 44px;

  font-variant-numeric: tabular-nums;
  overflow-wrap: anywhere;
}

/* Linear Progress Indicator */
.completion-section {
  padding-top: 24px;

  border-top: 1px solid var(--md-sys-color-outline-variant);
}

.completion-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;

  margin-bottom: 12px;

  font-size: var(--md-sys-typescale-title-medium-size);
}

.completion-heading strong {
  color: var(--md-sys-color-primary);
  font-weight: 500;
}

.completion-progress {
  display: block;

  width: 100%;
  height: 8px;

  border: none;
  border-radius: var(--md-sys-shape-corner-full);

  overflow: hidden;

  accent-color: var(--md-sys-color-primary);
  appearance: none;
}

.completion-progress::-webkit-progress-bar {
  background: var(--md-sys-color-secondary-container);
  border-radius: inherit;
}

.completion-progress::-webkit-progress-value {
  background: var(--md-sys-color-primary);
  border-radius: inherit;
}

.completion-progress::-moz-progress-bar {
  background: var(--md-sys-color-primary);
  border-radius: inherit;
}

.supporting-text {
  margin: 12px 0 0;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-small-size);
}

/* 图表布局 */
.charts-grid {
  display: grid;

  grid-template-columns:
    minmax(0, 1fr)
    minmax(0, 1fr);

  gap: 24px;
}

/* Outlined Card */
.chart-card {
  min-width: 0;

  padding: 24px;

  border: 1px solid var(--md-sys-color-outline-variant);

  border-radius: var(--md-sys-shape-corner-medium);

  background: var(--md-sys-color-surface);
}

.section-header {
  margin-bottom: 20px;
}

.section-header p {
  margin: 8px 0 0;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
  line-height: 20px;
}

/* 环形图图例 */
.priority-legend {
  display: flex;
  flex-direction: column;
  gap: 14px;

  padding: 8px 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 12px;

  font-size: var(--md-sys-typescale-body-medium-size);
}

.legend-dot {
  width: 12px;
  height: 12px;

  flex-shrink: 0;

  border-radius: 50%;
}

.legend-label {
  flex: 1;
}

.legend-value {
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

/* 分类图表 */
.category-chart-wrapper {
  max-height: 380px;

  overflow-y: auto;
}

.category-details {
  margin-top: 16px;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
}

.category-details summary {
  color: var(--md-sys-color-primary);
  cursor: pointer;
}

.category-details ul {
  margin: 12px 0 0;
  padding: 0;

  list-style: none;
}

.category-details li {
  display: flex;
  justify-content: space-between;
  gap: 16px;

  padding: 10px 0;

  border-bottom: 1px solid var(--md-sys-color-outline-variant);
}

/* 临期任务 */
.due-section {
  padding: 24px 0;
}

.due-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.due-list {
  overflow: hidden;

  background: var(--md-sys-color-surface-container-low);

  border-radius: var(--md-sys-shape-corner-medium);
}

/* MD3 List Item */
.due-item {
  display: flex;
  align-items: center;
  gap: 16px;

  width: 100%;
  min-height: 72px;
  padding: 12px 16px;

  border: none;

  border-bottom: 1px solid var(--md-sys-color-outline-variant);

  background: transparent;

  color: var(--md-sys-color-on-surface);

  text-align: left;
  cursor: pointer;
}

.due-item:last-child {
  border-bottom: none;
}

.due-item:hover {
  background: color-mix(
    in srgb,
    var(--md-sys-color-on-surface) 8%,
    transparent
  );
}

.task-icon {
  display: grid;
  place-items: center;

  width: 40px;
  height: 40px;
  flex-shrink: 0;

  border-radius: 50%;

  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

.task-icon svg {
  width: 20px;
  height: 20px;
}

.task-information {
  display: flex;
  flex-direction: column;
  gap: 4px;

  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: var(--md-sys-typescale-body-large-size);
  line-height: 24px;

  overflow-wrap: anywhere;
}

.task-supporting-text {
  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
  line-height: 20px;

  overflow-wrap: anywhere;
}

.due-date {
  flex-shrink: 0;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-label-medium-size);
}

/* 加载与空状态 */
.feedback {
  display: flex;
  flex-direction: column;
  align-items: center;

  padding: 80px 24px;

  color: var(--md-sys-color-on-surface-variant);

  text-align: center;
}

.feedback h2 {
  color: var(--md-sys-color-on-surface);

  font-size: var(--md-sys-typescale-title-large-size);
  font-weight: 400;
}

.loading-progress {
  width: 160px;

  accent-color: var(--md-sys-color-primary);
}

.empty-chart,
.empty-list {
  display: grid;
  place-items: center;

  min-height: 160px;

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-body-medium-size);
}

.empty-chart {
  min-height: 280px;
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
  .dashboard-workspace {
    flex-direction: column;
    height: auto;
    min-height: 100dvh;
    overflow: visible;
  }

  .sidebar {
    width: 100%;
    height: auto;

    padding: 16px;

    border-right: none;

    border-bottom: 1px solid var(--md-sys-color-outline-variant);
  }

  .main-content {
    overflow: visible;
  }

  .content-inner {
    padding: 24px 16px 48px;
  }

  .page-header {
    flex-wrap: wrap;
  }

  .page-header h1 {
    font-size: var(--md-sys-typescale-headline-medium-size);
  }

  .metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 24px;
  }

  .metric {
    padding: 0;
    border-right: none;
  }

  .overview-card,
  .chart-card {
    padding: 20px;
  }

  .due-header {
    flex-wrap: wrap;
  }

  .due-item {
    gap: 12px;
  }
}
</style>
