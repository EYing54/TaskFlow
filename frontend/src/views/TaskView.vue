<template>
  <div class="task-page">
    <!-- 页面专属侧边栏 -->
    <Teleport defer to="#workspace-sidebar-extra">
      <TaskSidebar
        :status="currentStatus"
        :counts="taskCounts"
        :disabled="isMutating"
        @change="changeStatus"
      />
    </Teleport>

    <div class="content-inner">
      <!-- 页面标题 -->
      <header class="page-header">
        <div>
          <h1 class="md-headline-large">我的任务</h1>

          <p class="page-description md-body-medium">
            管理日常事项，保持进度清晰。
          </p>
        </div>

        <span class="total-count md-body-medium"> 共 {{ total }} 项任务 </span>
      </header>

      <!-- 搜索与筛选 -->
      <TaskToolbar
        v-model:keyword="keyword"
        v-model:priority="currentPriority"
        v-model:category="currentCategory"
        :busy="taskBusy"
        :mutating="isMutating"
        :form-open="showCreate"
        :has-filters="hasFilters"
        @search="scheduleSearch"
        @filter="applyFilters"
        @reset="resetFilters"
        @toggle-form="toggleTaskForm"
      />

      <!-- 新建与编辑表单 -->
      <TaskForm
        v-if="showCreate"
        v-model="newTask"
        :editing="editingTaskId !== null"
        :saving="savingTask"
        :busy="taskBusy"
        :min-date="taskDateMin"
        :error-message="createError"
        @save="saveTask"
        @cancel="closeTaskForm"
      />

      <!-- 任务操作错误提示 -->
      <p v-if="updateError" class="operation-error md-body-medium" role="alert">
        {{ updateError }}
      </p>

      <!-- 任务列表 -->
      <TaskList
        :tasks="tasks"
        :loading="loading"
        :busy="taskBusy"
        :error-message="errorMessage"
        :deleting-task-id="deletingTaskId"
        @detail="openDetail"
        @edit="openEdit"
        @delete="requestDelete"
        @retry="loadTasks"
        @status-change="updateTaskStatus"
      />

      <!-- 分页控件 -->
      <BasePagination
        v-if="!loading && !errorMessage"
        :current-page="currentPage"
        :total-pages="displayPages"
        :page-size="pageSize"
        :total="total"
        :first-record="firstRecord"
        :last-record="lastRecord"
        :disabled="taskBusy"
        @page-change="changePage"
        @size-change="changePageSize"
      />
    </div>

    <!-- 任务详情 -->
    <TaskDetail
      v-if="detailTaskId !== null"
      :task-id="detailTaskId"
      @close="closeDetail"
    />

    <!-- 删除确认弹窗 -->
    <ConfirmDialog
      v-if="pendingDeleteTask"
      title="删除任务"
      :message="deleteMessage"
      confirm-text="删除"
      cancel-text="取消"
      danger
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />

    <!-- 操作反馈 -->
    <BaseSnackbar :notification="notification" @close="dismissNotification" />
  </div>
</template>

<script setup>
import { ref, computed } from "vue";

import TaskSidebar from "../components/task/TaskSidebar.vue";
import TaskToolbar from "../components/task/TaskToolbar.vue";
import TaskForm from "../components/task/TaskForm.vue";
import TaskList from "../components/task/TaskList.vue";

import BasePagination from "../components/common/BasePagination.vue";
import ConfirmDialog from "../components/common/ConfirmDialog.vue";
import BaseSnackbar from "../components/common/BaseSnackbar.vue";

import TaskDetail from "../components/task/TaskDetail.vue";

import { useTasks } from "../composables/useTasks";

const {
  tasks,
  loading,
  errorMessage,

  keyword,
  currentStatus,
  currentPriority,
  currentCategory,
  hasFilters,

  currentPage,
  pageSize,
  total,
  displayPages,
  firstRecord,
  lastRecord,
  taskCounts,

  taskBusy,
  isMutating,
  deletingTaskId,
  updateError,

  notification,
  dismissNotification,

  detailTaskId,

  showCreate,
  savingTask,
  createError,
  editingTaskId,
  newTask,
  taskDateMin,

  loadTasks,
  scheduleSearch,
  applyFilters,
  changeStatus,
  resetFilters,

  changePage,
  changePageSize,

  openDetail,
  closeDetail,

  toggleTaskForm,
  closeTaskForm,
  openEdit,
  saveTask,

  updateTaskStatus,
  deleteTask,
} = useTasks();

// 等待确认删除的任务
const pendingDeleteTask = ref(null);

// 删除确认提示
const deleteMessage = computed(() => {
  if (!pendingDeleteTask.value) {
    return "";
  }

  return `确定删除任务“${pendingDeleteTask.value.title}”吗？\n删除后无法恢复。`;
});

// 请求删除任务
const requestDelete = (task) => {
  if (taskBusy.value || pendingDeleteTask.value) {
    return;
  }

  pendingDeleteTask.value = task;
};

// 取消删除
const cancelDelete = () => {
  pendingDeleteTask.value = null;
};

// 确认删除
const confirmDelete = async () => {
  const task = pendingDeleteTask.value;

  pendingDeleteTask.value = null;

  if (!task) {
    return;
  }

  await deleteTask(task);
};
</script>

<style scoped>
.task-page {
  min-height: 100%;

  background: var(--md-sys-color-surface);
  color: var(--md-sys-color-on-surface);
}

.content-inner {
  max-width: 1080px;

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

.total-count {
  color: var(--md-sys-color-on-surface-variant);

  white-space: nowrap;
}

/* 操作失败反馈 */
.operation-error {
  margin: 0 0 var(--app-spacing-4);
  padding: var(--app-spacing-4);

  border-radius: var(--md-sys-shape-corner-medium);

  background: var(--md-sys-color-error-container);
  color: var(--md-sys-color-on-error-container);
}

@media (max-width: 1100px) {
  .content-inner {
    padding: 32px 24px 64px;
  }
}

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
