<template>
  <section class="chart-card md-card md-card--outlined">
    <header class="section-header">
      <h2 class="md-title-large">优先级分布</h2>

      <p class="md-body-medium">全部任务的优先级构成</p>
    </header>

    <template v-if="hasData">
      <DashboardChart
        :option="chartOption"
        :height="250"
        label="任务优先级分布环形图"
      />

      <!-- 图例 -->
      <ul class="priority-legend">
        <li
          v-for="item in chartData"
          :key="item.priority"
          class="legend-item md-body-medium"
        >
          <span
            class="legend-dot"
            :style="{
              backgroundColor: item.itemStyle.color,
            }"
            aria-hidden="true"
          ></span>

          <span class="legend-label">
            {{ item.name }}
          </span>

          <span class="legend-value">
            {{ item.value }}
          </span>
        </li>
      </ul>
    </template>

    <div v-else class="empty-state md-body-medium">暂无优先级统计数据</div>
  </section>
</template>

<script setup>
import { computed } from "vue";

import DashboardChart from "./DashboardChart.vue";

import { TASK_PRIORITY, TASK_PRIORITY_LABELS } from "../../constants/task";

import { getChartTheme } from "../../utils/chartTheme";

const props = defineProps({
  distribution: {
    type: Array,
    required: true,
  },
});

const theme = getChartTheme();

// 优先级颜色
const priorityColors = {
  [TASK_PRIORITY.HIGH]: theme.error,
  [TASK_PRIORITY.MEDIUM]: theme.primary,
  [TASK_PRIORITY.LOW]: theme.tertiary,
};

// 转换为ECharts数据格式
const chartData = computed(() =>
  props.distribution.map((item) => ({
    priority: item.priority,

    name: TASK_PRIORITY_LABELS[item.priority] || "未知优先级",

    value: item.cnt,

    itemStyle: {
      color: priorityColors[item.priority] || theme.outline,
    },
  })),
);

// 是否存在有效统计数据
const hasData = computed(() => chartData.value.some((item) => item.value > 0));

// 环形图配置
const chartOption = computed(() => ({
  animation: theme.animation,

  textStyle: {
    fontFamily: theme.fontFamily,
  },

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

      itemStyle: {
        borderRadius: 4,
        borderWidth: 3,
        borderColor: theme.surface,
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

      data: chartData.value,
    },
  ],
}));
</script>

<style scoped>
.chart-card {
  min-width: 0;
}

/* 图表标题 */
.section-header {
  margin-bottom: var(--app-spacing-5);
}

.section-header h2 {
  margin: 0;
}

.section-header p {
  margin: var(--app-spacing-2) 0 0;

  color: var(--md-sys-color-on-surface-variant);
}

/* 图例 */
.priority-legend {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-3);

  margin: 0;
  padding: 8px 12px;

  list-style: none;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: var(--app-spacing-3);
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

/* 空数据状态 */
.empty-state {
  display: grid;
  place-items: center;

  min-height: 280px;

  color: var(--md-sys-color-on-surface-variant);

  text-align: center;
}

@media (max-width: 720px) {
  .chart-card {
    padding: var(--app-spacing-5);
  }
}
</style>
