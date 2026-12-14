<template>
  <section class="overview-card md-card md-card--filled">
    <h2 class="section-title md-title-large">任务概览</h2>

    <!-- 核心统计指标 -->
    <dl class="metrics">
      <div v-for="metric in metrics" :key="metric.label" class="metric">
        <dt class="md-body-medium">
          {{ metric.label }}
        </dt>

        <dd>{{ metric.value }}</dd>
      </div>
    </dl>

    <hr class="md-divider" />

    <!-- 任务完成率 -->
    <div class="completion-section">
      <div class="completion-heading md-title-medium">
        <span>任务完成率</span>

        <strong>{{ overview.rate }}%</strong>
      </div>

      <progress
        class="completion-progress"
        :value="overview.rate"
        max="100"
        aria-label="任务完成率"
      ></progress>

      <p class="supporting-text md-body-small">
        已完成 {{ overview.done }} 项任务， 共 {{ overview.total }} 项
      </p>
    </div>
  </section>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  overview: {
    type: Object,
    required: true,
  },
});

// 核心统计指标
const metrics = computed(() => [
  {
    label: "任务总数",
    value: props.overview.total,
  },
  {
    label: "待办任务",
    value: props.overview.todo,
  },
  {
    label: "进行中",
    value: props.overview.inProgress,
  },
  {
    label: "已完成",
    value: props.overview.done,
  },
]);
</script>

<style scoped>
.section-title {
  margin: 0;
}

/* 核心统计指标 */
.metrics {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--app-spacing-4);

  margin: 28px 0;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-2);

  min-width: 0;
  padding-left: var(--app-spacing-4);

  border-left: 1px solid var(--md-sys-color-outline-variant);
}

.metric:first-child {
  padding-left: 0;
  border-left: none;
}

.metric dt {
  color: var(--md-sys-color-on-surface-variant);
}

.metric dd {
  margin: 0;

  color: var(--md-sys-color-on-surface);

  font-size: var(--md-sys-typescale-display-small-size);
  font-weight: var(--md-sys-typescale-display-small-weight);
  line-height: var(--md-sys-typescale-display-small-line-height);

  font-variant-numeric: tabular-nums;
  overflow-wrap: anywhere;
}

/* 任务完成率 */
.completion-section {
  padding-top: var(--app-spacing-6);
}

.completion-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;

  margin-bottom: var(--app-spacing-3);
}

.completion-heading strong {
  color: var(--md-sys-color-primary);
  font-weight: 500;
}

/* 进度条 */
.completion-progress {
  display: block;

  width: 100%;
  height: 8px;

  border: none;
  border-radius: var(--md-sys-shape-corner-full);

  background: var(--md-sys-color-secondary-container);

  overflow: hidden;
  appearance: none;

  accent-color: var(--md-sys-color-primary);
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
  margin: var(--app-spacing-3) 0 0;

  color: var(--md-sys-color-on-surface-variant);
}

@media (max-width: 900px) {
  .metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--app-spacing-6);
  }

  .metric {
    padding-left: 0;
    border-left: none;
  }
}

@media (max-width: 720px) {
  .overview-card {
    padding: var(--app-spacing-5);
  }
}
</style>
