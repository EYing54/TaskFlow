<template>
  <section class="chart-card md-card md-card--outlined">
    <header class="section-header">
      <h2 class="md-title-large">分类分布</h2>

      <p class="md-body-medium">不同任务分类的数量</p>
    </header>

    <template v-if="distribution.length > 0">
      <!-- 分类柱状图 -->
      <div class="chart-wrapper">
        <DashboardChart
          :option="chartOption"
          :height="chartHeight"
          label="任务分类分布柱状图"
        />
      </div>

      <!-- 完整分类数据 -->
      <details class="category-details">
        <summary class="md-label-large">查看完整分类数据</summary>

        <ul>
          <li
            v-for="item in distribution"
            :key="item.category"
            class="md-body-medium"
          >
            <span class="category-name">
              {{ item.category }}
            </span>

            <span class="category-count"> {{ item.cnt }}项 </span>
          </li>
        </ul>
      </details>
    </template>

    <div v-else class="empty-state md-body-medium">暂无分类统计数据</div>
  </section>
</template>

<script setup>
import { computed } from "vue";

import DashboardChart from "./DashboardChart.vue";

import { getChartTheme } from "../../utils/chartTheme";

const props = defineProps({
  distribution: {
    type: Array,
    required: true,
  },
});

const theme = getChartTheme();

// 根据分类数量动态计算图表高度
const chartHeight = computed(() =>
  Math.max(250, props.distribution.length * 40 + 48),
);

// 柱状图配置
const chartOption = computed(() => ({
  animation: theme.animation,

  textStyle: {
    fontFamily: theme.fontFamily,
  },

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
      color: theme.onSurfaceVariant,
    },

    splitLine: {
      lineStyle: {
        color: theme.outlineVariant,
      },
    },
  },

  yAxis: {
    type: "category",
    inverse: true,

    data: props.distribution.map((item) => item.category),

    axisLine: {
      show: false,
    },

    axisTick: {
      show: false,
    },

    axisLabel: {
      color: theme.onSurfaceVariant,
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
        color: theme.primary,
        borderRadius: [0, 12, 12, 0],
      },

      label: {
        show: true,
        position: "right",
        color: theme.onSurface,
      },

      data: props.distribution.map((item) => item.cnt),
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

/* 图表滚动区域 */
.chart-wrapper {
  max-height: 380px;

  overflow-y: auto;

  scrollbar-width: thin;
  scrollbar-color: var(--md-sys-color-outline-variant) transparent;
}

/* 完整分类数据 */
.category-details {
  margin-top: var(--app-spacing-4);

  color: var(--md-sys-color-on-surface-variant);
}

.category-details summary {
  padding: var(--app-spacing-2) 0;

  color: var(--md-sys-color-primary);

  cursor: pointer;
}

.category-details summary:focus-visible {
  outline: 2px solid var(--md-sys-color-primary);
  outline-offset: 2px;
}

.category-details ul {
  margin: var(--app-spacing-3) 0 0;
  padding: 0;

  list-style: none;
}

.category-details li {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--app-spacing-4);

  padding: 12px 0;

  border-bottom: 1px solid var(--md-sys-color-outline-variant);
}

.category-details li:last-child {
  border-bottom: none;
}

.category-name {
  min-width: 0;

  overflow-wrap: anywhere;
}

.category-count {
  flex-shrink: 0;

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
