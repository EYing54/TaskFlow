// 任务状态
export const TASK_STATUS = Object.freeze({
  TODO: 0,
  IN_PROGRESS: 1,
  DONE: 2,
});

// 任务状态名称
export const TASK_STATUS_LABELS = Object.freeze({
  [TASK_STATUS.TODO]: "待办",
  [TASK_STATUS.IN_PROGRESS]: "进行中",
  [TASK_STATUS.DONE]: "已完成",
});

// 任务优先级
export const TASK_PRIORITY = Object.freeze({
  HIGH: 1,
  MEDIUM: 2,
  LOW: 3,
});

// 任务优先级名称
export const TASK_PRIORITY_LABELS = Object.freeze({
  [TASK_PRIORITY.HIGH]: "高优先级",
  [TASK_PRIORITY.MEDIUM]: "中优先级",
  [TASK_PRIORITY.LOW]: "低优先级",
});

// 任务来源
export const TASK_SOURCE_LABELS = Object.freeze({
  1: "手动创建",
  2: "AI生成",
});

// 任务状态筛选选项
export const TASK_STATUS_FILTERS = Object.freeze([
  Object.freeze({
    label: "全部任务",
    value: "all",
  }),
  ...Object.entries(TASK_STATUS_LABELS).map(([value, label]) =>
    Object.freeze({
      label,
      value,
    }),
  ),
]);

// 默认任务分类
export const DEFAULT_TASK_CATEGORY = "学习";

// 默认分页数量
export const DEFAULT_PAGE_SIZE = 10;

// 搜索防抖时间
export const TASK_SEARCH_DELAY = 300;
