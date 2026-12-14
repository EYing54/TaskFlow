<template>
  <div
    ref="chartContainer"
    class="chart-container"
    :style="{ height: `${height}px` }"
    role="img"
    :aria-label="label"
  ></div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from "vue";

import * as echarts from "echarts/core";

import { PieChart, BarChart } from "echarts/charts";

import { GridComponent, TooltipComponent } from "echarts/components";

import { SVGRenderer } from "echarts/renderers";

// 按需注册ECharts组件
echarts.use([PieChart, BarChart, GridComponent, TooltipComponent, SVGRenderer]);

const props = defineProps({
  option: {
    type: Object,
    required: true,
  },

  height: {
    type: Number,
    default: 280,
  },

  label: {
    type: String,
    required: true,
  },
});

const chartContainer = ref(null);

let chart = null;
let resizeObserver = null;

// 初始化图表
const initializeChart = () => {
  if (!chartContainer.value) {
    return;
  }

  chart = echarts.init(chartContainer.value, null, {
    renderer: "svg",
  });

  chart.setOption(props.option);

  // 监听图表容器尺寸变化
  resizeObserver = new ResizeObserver(() => {
    chart?.resize();
  });

  resizeObserver.observe(chartContainer.value);
};

// 更新图表配置
watch(
  () => props.option,
  (option) => {
    chart?.setOption(option, {
      notMerge: true,
    });
  },
);

// 初始化图表
onMounted(initializeChart);

// 释放图表资源
onBeforeUnmount(() => {
  resizeObserver?.disconnect();

  chart?.dispose();

  resizeObserver = null;
  chart = null;
});
</script>

<style scoped>
.chart-container {
  width: 100%;
  min-width: 0;
}
</style>
