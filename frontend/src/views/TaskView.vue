<template>
  <div class="workspace">
    <!-- 左侧导航栏 -->
    <aside class="sidebar">
      <WorkspaceNavigation />

      <div class="nav-group">
        <p class="nav-heading">任务筛选</p>

        <button
          v-for="item in navigation"
          :key="item.value"
          type="button"
          class="nav-item"
          :class="{ active: currentStatus === item.value }"
          :disabled="isMutating"
          @click="changeStatus(item.value)"
        >
          <span>{{ item.label }}</span>

          <span class="nav-count">
            {{ getCount(item.value) }}
          </span>
        </button>
      </div>

      <UserMenu />
    </aside>

    <!-- 右侧主要内容 -->
    <main class="main-content">
      <div class="content-inner">
        <!-- 页面标题 -->
        <header class="page-header">
          <div>
            <h1>我的任务</h1>
            <p>管理日常事项，保持进度清晰。</p>
          </div>

          <span class="total-count"> 共 {{ total }} 项任务 </span>
        </header>

        <!-- 搜索与新建任务 -->
        <div class="toolbar">
          <input
            v-model="keyword"
            type="search"
            class="search-input"
            placeholder="搜索任务..."
            aria-label="搜索任务"
            maxlength="100"
            :disabled="isMutating"
            @input="scheduleSearch"
          />

          <button
            type="button"
            class="create-button"
            :disabled="taskBusy"
            @click="toggleTaskForm"
          >
            {{ showCreate ? "收起表单" : "+ 新建任务" }}
          </button>
        </div>

        <!-- 筛选工具栏 -->
        <div class="filter-bar">
          <select
            v-model="currentPriority"
            class="filter-select"
            aria-label="筛选优先级"
            :disabled="isMutating"
            @change="applyFilters"
          >
            <option value="">全部优先级</option>
            <option value="1">高优先级</option>
            <option value="2">中优先级</option>
            <option value="3">低优先级</option>
          </select>

          <input
            v-model="currentCategory"
            type="text"
            class="category-input"
            placeholder="按分类筛选"
            aria-label="筛选任务分类"
            maxlength="30"
            :disabled="isMutating"
            @input="scheduleSearch"
          />

          <button
            type="button"
            class="reset-button"
            :disabled="isMutating || !hasFilters"
            @click="resetFilters"
          >
            重置筛选
          </button>
        </div>

        <!-- 新建/编辑任务表单 -->
        <form v-if="showCreate" class="create-form" @submit.prevent="saveTask">
          <h2>
            {{ editingTaskId === null ? "创建任务" : "编辑任务" }}
          </h2>

          <div class="form-group">
            <label for="task-title">任务标题</label>

            <input
              id="task-title"
              v-model="newTask.title"
              type="text"
              placeholder="输入任务标题"
              maxlength="100"
              :disabled="savingTask"
              required
            />
          </div>

          <div class="form-group">
            <label for="task-description">任务描述</label>

            <textarea
              id="task-description"
              v-model="newTask.description"
              placeholder="添加任务描述（可选）"
              maxlength="2000"
              rows="3"
              :disabled="savingTask"
            ></textarea>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="task-priority">优先级</label>

              <select
                id="task-priority"
                v-model.number="newTask.priority"
                :disabled="savingTask"
              >
                <option :value="1">高优先级</option>
                <option :value="2">中优先级</option>
                <option :value="3">低优先级</option>
              </select>
            </div>

            <div class="form-group">
              <label for="task-category">分类</label>

              <input
                id="task-category"
                v-model="newTask.category"
                type="text"
                placeholder="例如：学习"
                maxlength="30"
                :disabled="savingTask"
              />
            </div>
          </div>

          <div class="form-group">
            <label for="task-date">截止日期</label>

            <input
              id="task-date"
              v-model="newTask.dueDate"
              type="date"
              :min="taskDateMin"
              :disabled="savingTask"
            />
          </div>

          <p v-if="createError" class="form-error" role="alert">
            {{ createError }}
          </p>

          <div class="form-actions">
            <button
              type="button"
              class="cancel-button"
              :disabled="taskBusy"
              @click="closeTaskForm"
            >
              取消
            </button>

            <button type="submit" class="submit-button" :disabled="taskBusy">
              {{
                savingTask
                  ? "保存中..."
                  : editingTaskId === null
                    ? "确认创建"
                    : "保存修改"
              }}
            </button>
          </div>
        </form>

        <!-- 任务操作错误提示 -->
        <p v-if="updateError" class="update-error" role="alert">
          {{ updateError }}
        </p>

        <!-- 任务列表标题 -->
        <div class="list-heading">
          <span>任务</span>
          <span>操作 / 状态 / 截止日期</span>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="feedback">正在加载任务...</div>

        <!-- 查询失败 -->
        <div v-else-if="errorMessage" class="feedback">
          <p>{{ errorMessage }}</p>

          <button type="button" @click="loadTasks">重新加载</button>
        </div>

        <!-- 空列表 -->
        <div v-else-if="tasks.length === 0" class="feedback">
          暂无符合条件的任务
        </div>

        <!-- 任务列表 -->
        <div v-else class="task-list">
          <article v-for="task in tasks" :key="task.id" class="task-row">
            <!-- 任务完成按钮 -->
            <button
              type="button"
              class="task-indicator"
              :class="{ completed: task.status === 2 }"
              :disabled="taskBusy"
              :aria-label="task.status === 2 ? '恢复待办' : '完成任务'"
              @click="updateTaskStatus(task.id, task.status === 2 ? 0 : 2)"
            >
              {{ task.status === 2 ? "✓" : "" }}
            </button>

            <!-- 任务信息 -->
            <div class="task-info">
              <h3 :class="{ done: task.status === 2 }">
                <button
                  type="button"
                  class="task-title-button"
                  :disabled="taskBusy"
                  @click="openDetail(task.id)"
                >
                  {{ task.title }}
                </button>
              </h3>

              <p v-if="task.description">
                {{ task.description }}
              </p>

              <div class="task-meta">
                <span>{{ task.category || "未分类" }}</span>

                <span class="meta-separator">·</span>

                <span :class="'priority-' + task.priority">
                  {{ priorityLabels[task.priority] || "普通" }}
                </span>
              </div>
            </div>

            <!-- 任务操作 -->
            <div class="task-side">
              <div class="task-actions">
                <button
                  type="button"
                  class="detail-button"
                  :disabled="taskBusy"
                  @click="openDetail(task.id)"
                >
                  详情
                </button>

                <button
                  type="button"
                  class="edit-button"
                  :disabled="taskBusy"
                  @click="openEdit(task)"
                >
                  编辑
                </button>

                <button
                  type="button"
                  class="delete-button"
                  :disabled="taskBusy"
                  @click="deleteTask(task)"
                >
                  {{ deletingTaskId === task.id ? "删除中..." : "删除" }}
                </button>
              </div>

              <select
                class="status-select"
                :class="'status-' + task.status"
                :value="task.status"
                :disabled="taskBusy"
                aria-label="任务状态"
                @change="updateTaskStatus(task.id, Number($event.target.value))"
              >
                <option
                  v-for="(label, value) in statusLabels"
                  :key="value"
                  :value="value"
                >
                  {{ label }}
                </option>
              </select>

              <time v-if="task.dueDate">
                {{ task.dueDate }}
              </time>

              <span v-else class="no-date"> 无截止日期 </span>
            </div>
          </article>
        </div>

        <!-- 分页区域 -->
        <div v-if="!loading && !errorMessage" class="pagination">
          <div class="pagination-info">
            <span>
              显示 {{ firstRecord }} - {{ lastRecord }} 项， 共 {{ total }} 项
            </span>

            <select
              v-model.number="pageSize"
              class="page-size-select"
              aria-label="每页任务数量"
              :disabled="taskBusy"
              @change="changePageSize"
            >
              <option :value="10">10条/页</option>
              <option :value="20">20条/页</option>
              <option :value="50">50条/页</option>
            </select>
          </div>

          <div class="pagination-controls">
            <button
              type="button"
              class="page-button"
              :disabled="taskBusy || currentPage <= 1"
              @click="changePage(currentPage - 1)"
            >
              上一页
            </button>

            <button
              v-for="page in visiblePages"
              :key="page"
              type="button"
              class="page-button page-number"
              :class="{ active: page === currentPage }"
              :aria-current="page === currentPage ? 'page' : undefined"
              :disabled="taskBusy || page === currentPage"
              @click="changePage(page)"
            >
              {{ page }}
            </button>

            <button
              type="button"
              class="page-button"
              :disabled="taskBusy || currentPage >= displayPages"
              @click="changePage(currentPage + 1)"
            >
              下一页
            </button>

            <span class="page-summary">
              {{ currentPage }} / {{ displayPages }}
            </span>
          </div>
        </div>
      </div>
    </main>

    <!-- 任务详情弹窗 -->
    <TaskDetail
      v-if="detailTaskId !== null"
      :task-id="detailTaskId"
      @close="closeDetail"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";

import * as taskApi from "../api/task";

import UserMenu from "../components/UserMenu.vue";
import TaskDetail from "../components/TaskDetail.vue";
import WorkspaceNavigation from "../components/WorkspaceNavigation.vue";

// 任务列表状态
const tasks = ref([]);
const loading = ref(true);
const errorMessage = ref("");

// 查询条件
const keyword = ref("");
const currentStatus = ref("all");
const currentPriority = ref("");
const currentCategory = ref("");

// 分页状态
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const totalPages = ref(0);

// 全局任务数量
const taskCounts = ref({
  all: 0,
  0: 0,
  1: 0,
  2: 0,
});

// 搜索防抖与请求控制
let searchTimer = null;
let requestVersion = 0;
let disposed = false;

// 任务状态修改与删除
const updatingTaskId = ref(null);
const deletingTaskId = ref(null);
const updateError = ref("");

// 任务详情状态
const detailTaskId = ref(null);

// 新建和编辑任务状态
const showCreate = ref(false);
const savingTask = ref(false);
const createError = ref("");
const editingTaskId = ref(null);

// 保存编辑任务时的原始截止日期
const originalDueDate = ref("");

// 是否正在执行数据库修改操作
const isMutating = computed(
  () =>
    updatingTaskId.value !== null ||
    deletingTaskId.value !== null ||
    savingTask.value,
);

// 是否禁止任务操作
const taskBusy = computed(() => loading.value || isMutating.value);

// 是否存在筛选条件
const hasFilters = computed(
  () =>
    keyword.value.trim() !== "" ||
    currentStatus.value !== "all" ||
    currentPriority.value !== "" ||
    currentCategory.value.trim() !== "",
);

// 空任务表单
const createEmptyTask = () => ({
  title: "",
  description: "",
  priority: 2,
  category: "学习",
  dueDate: "",
});

const newTask = ref(createEmptyTask());

// 当前日期
const today = new Date();

const minDueDate = [
  today.getFullYear(),
  String(today.getMonth() + 1).padStart(2, "0"),
  String(today.getDate()).padStart(2, "0"),
].join("-");

// 根据任务原始日期动态计算最小可选日期
const taskDateMin = computed(() => {
  const isKeepingExistingOverdueDate =
    originalDueDate.value !== "" &&
    originalDueDate.value < minDueDate &&
    newTask.value.dueDate === originalDueDate.value;

  return isKeepingExistingOverdueDate ? originalDueDate.value : minDueDate;
});

// 导航配置
const navigation = [
  { label: "全部任务", value: "all" },
  { label: "待办", value: "0" },
  { label: "进行中", value: "1" },
  { label: "已完成", value: "2" },
];

// 任务状态
const statusLabels = {
  0: "待办",
  1: "进行中",
  2: "已完成",
};

// 任务优先级
const priorityLabels = {
  1: "高优先级",
  2: "中优先级",
  3: "低优先级",
};

// 获取全局任务数量
const getCount = (status) => {
  return taskCounts.value[status] ?? 0;
};

// 至少显示一页
const displayPages = computed(() => Math.max(1, totalPages.value));

// 当前页第一条记录的序号
const firstRecord = computed(() => {
  if (total.value === 0 || tasks.value.length === 0) {
    return 0;
  }

  return (currentPage.value - 1) * pageSize.value + 1;
});

// 当前页最后一条记录的序号
const lastRecord = computed(() => {
  if (total.value === 0 || tasks.value.length === 0) {
    return 0;
  }

  return Math.min(
    (currentPage.value - 1) * pageSize.value + tasks.value.length,
    total.value,
  );
});

// 计算需要显示的页码，最多显示5个
const visiblePages = computed(() => {
  const pages = displayPages.value;
  const maxVisible = 5;

  let start = Math.max(1, currentPage.value - Math.floor(maxVisible / 2));

  let end = Math.min(pages, start + maxVisible - 1);

  start = Math.max(1, end - maxVisible + 1);

  const result = [];

  for (let page = start; page <= end; page++) {
    result.push(page);
  }

  return result;
});

// 构造分页查询参数
const buildQueryParams = () => {
  return {
    page: currentPage.value,
    size: pageSize.value,

    keyword: keyword.value.trim() || undefined,

    status:
      currentStatus.value === "all" ? undefined : Number(currentStatus.value),

    priority:
      currentPriority.value === "" ? undefined : Number(currentPriority.value),

    category: currentCategory.value.trim() || undefined,
  };
};

// 清除搜索定时器
const clearSearchTimer = () => {
  if (searchTimer !== null) {
    clearTimeout(searchTimer);

    searchTimer = null;
  }
};

// 分页查询任务列表
const loadTasks = async () => {
  if (disposed) {
    return;
  }

  clearSearchTimer();

  const version = ++requestVersion;

  loading.value = true;
  errorMessage.value = "";

  try {
    while (true) {
      const response = await taskApi.getTaskPage(buildQueryParams());

      // 忽略已经过期的请求结果
      if (disposed || version !== requestVersion) {
        return;
      }

      const data = response.data;

      const lastPage = Math.max(1, data.pages);

      // 删除最后一页的最后一条任务后自动回退
      if (currentPage.value > lastPage) {
        currentPage.value = lastPage;

        continue;
      }

      tasks.value = data.records;
      total.value = data.total;
      totalPages.value = data.pages;
      currentPage.value = data.page;
      pageSize.value = data.size;
      taskCounts.value = data.counts;

      break;
    }
  } catch (error) {
    if (disposed || version !== requestVersion) {
      return;
    }

    tasks.value = [];

    errorMessage.value = error.response?.data?.message || "任务加载失败";
  } finally {
    // 只有最新请求可以结束加载状态
    if (!disposed && version === requestVersion) {
      loading.value = false;
    }
  }
};

// 搜索防抖
const scheduleSearch = () => {
  if (isMutating.value) {
    return;
  }

  clearSearchTimer();

  // 立即使此前的查询请求失效
  requestVersion++;

  currentPage.value = 1;
  loading.value = true;
  errorMessage.value = "";

  searchTimer = setTimeout(() => {
    searchTimer = null;

    loadTasks();
  }, 300);
};

// 应用筛选条件
const applyFilters = () => {
  if (isMutating.value) {
    return;
  }

  currentPage.value = 1;

  loadTasks();
};

// 切换任务状态筛选
const changeStatus = (status) => {
  if (isMutating.value || currentStatus.value === status) {
    return;
  }

  currentStatus.value = status;

  applyFilters();
};

// 重置所有筛选条件
const resetFilters = () => {
  if (isMutating.value) {
    return;
  }

  keyword.value = "";
  currentStatus.value = "all";
  currentPriority.value = "";
  currentCategory.value = "";

  applyFilters();
};

// 切换页码
const changePage = (page) => {
  if (
    taskBusy.value ||
    page < 1 ||
    page > displayPages.value ||
    page === currentPage.value
  ) {
    return;
  }

  currentPage.value = page;

  loadTasks();
};

// 修改每页任务数量
const changePageSize = () => {
  if (isMutating.value) {
    return;
  }

  currentPage.value = 1;

  loadTasks();
};

// 打开任务详情
const openDetail = (taskId) => {
  if (taskBusy.value) {
    return;
  }

  detailTaskId.value = taskId;
};

// 关闭任务详情
const closeDetail = () => {
  detailTaskId.value = null;
};

// 重置表单
const resetTaskForm = () => {
  editingTaskId.value = null;
  originalDueDate.value = "";
  newTask.value = createEmptyTask();
  createError.value = "";
};

// 打开或收起任务表单
const toggleTaskForm = () => {
  if (taskBusy.value) {
    return;
  }

  if (showCreate.value) {
    closeTaskForm();

    return;
  }

  resetTaskForm();

  showCreate.value = true;
};

// 关闭任务表单
const closeTaskForm = () => {
  showCreate.value = false;

  resetTaskForm();
};

// 打开编辑表单并填入原任务信息
const openEdit = (task) => {
  if (taskBusy.value) {
    return;
  }

  editingTaskId.value = task.id;
  originalDueDate.value = task.dueDate || "";

  newTask.value = {
    title: task.title || "",
    description: task.description || "",
    priority: task.priority ?? 2,
    category: task.category || "学习",
    dueDate: task.dueDate || "",
  };

  createError.value = "";
  updateError.value = "";
  showCreate.value = true;
};

// 新建或编辑任务
const saveTask = async () => {
  if (taskBusy.value) {
    return;
  }

  createError.value = "";

  if (!newTask.value.title.trim()) {
    createError.value = "任务标题不能为空";

    return;
  }

  const payload = {
    title: newTask.value.title.trim(),
    description: newTask.value.description,
    priority: newTask.value.priority,
    category: newTask.value.category.trim() || "学习",
    dueDate: newTask.value.dueDate || null,
  };

  savingTask.value = true;

  try {
    if (editingTaskId.value === null) {
      // 新建任务
      await taskApi.createTask(payload);

      // 新任务按创建时间排列在第一页
      currentPage.value = 1;
    } else {
      // 编辑任务
      await taskApi.updateTask(editingTaskId.value, payload);
    }

    closeTaskForm();

    // 重新获取分页结果与全局统计
    await loadTasks();
  } catch (error) {
    createError.value = error.response?.data?.message || "保存任务失败";
  } finally {
    savingTask.value = false;
  }
};

// 修改任务状态
const updateTaskStatus = async (taskId, status) => {
  if (taskBusy.value) {
    return;
  }

  const task = tasks.value.find((item) => item.id === taskId);

  if (!task || task.status === status) {
    return;
  }

  updateError.value = "";
  updatingTaskId.value = taskId;

  try {
    await taskApi.updateTaskStatus(taskId, status);

    // 状态变化可能导致任务不再满足当前筛选条件
    await loadTasks();
  } catch (error) {
    updateError.value = error.response?.data?.message || "任务状态修改失败";

    await loadTasks();
  } finally {
    updatingTaskId.value = null;
  }
};

// 删除任务
const deleteTask = async (task) => {
  if (taskBusy.value) {
    return;
  }

  const confirmed = window.confirm(
    `确定删除任务“${task.title}”吗？删除后无法恢复。`,
  );

  if (!confirmed) {
    return;
  }

  updateError.value = "";
  deletingTaskId.value = task.id;

  try {
    await taskApi.deleteTask(task.id);

    if (editingTaskId.value === task.id) {
      closeTaskForm();
    }

    // 删除后重新获取分页数据
    await loadTasks();
  } catch (error) {
    updateError.value = error.response?.data?.message || "任务删除失败";
  } finally {
    deletingTaskId.value = null;
  }
};

// 页面加载后查询任务
onMounted(loadTasks);

// 页面卸载时清理定时器并使未完成的查询失效
onBeforeUnmount(() => {
  disposed = true;

  clearSearchTimer();

  requestVersion++;
});
</script>

<style scoped>
/* 整体布局 */
.workspace {
  display: flex;
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
  background: #fff;
  color: #242424;
}

/* 左侧导航栏 */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;

  width: 236px;
  height: 100%;
  box-sizing: border-box;
  flex-shrink: 0;

  padding: 24px 14px;

  background: var(--md-sys-color-surface-container-low);

  border-right: 1px solid var(--md-sys-color-outline-variant);

  overflow-y: auto;
}

.nav-heading {
  margin: 0 0 16px;
  padding: 0 12px;
  color: #999;
  font-size: 12px;
  font-weight: 600;
}

.nav-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 7px;
  background: transparent;
  color: #666;
  font-size: 14px;
  text-align: left;
  cursor: pointer;
}

.nav-item:hover {
  background: #ededeb;
}

.nav-item.active {
  background: #e6ebe5;
  color: #32644e;
  font-weight: 600;
}

.nav-item:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.nav-count {
  color: #999;
  font-size: 12px;
  font-weight: 400;
}

/* 右侧滚动区域 */
.main-content {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
}

.content-inner {
  max-width: 980px;
  margin: 0 auto;
  padding: 64px 48px 100px;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  margin-bottom: 36px;
}

.page-header h1 {
  margin: 0 0 10px;
  color: #222;
  font-size: 28px;
  font-weight: 650;
  letter-spacing: -0.8px;
}

.page-header p {
  margin: 0;
  color: #999;
  font-size: 13px;
}

.total-count {
  color: #999;
  font-size: 13px;
  white-space: nowrap;
}

/* 搜索工具栏 */
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.search-input {
  flex: 1;
  min-width: 0;
  padding: 12px 15px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  background: #fafafa;
  color: #333;
  outline: none;
  font-size: 14px;
}

.search-input:focus {
  border-color: #7ca795;
  background: #fff;
}

.create-button {
  padding: 12px 18px;
  border: none;
  border-radius: 8px;
  background: #397c65;
  color: #fff;
  font-size: 14px;
  white-space: nowrap;
  cursor: pointer;
}

.create-button:hover {
  background: #306b57;
}

.create-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 筛选工具栏 */
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-bottom: 28px;
}

.filter-select,
.category-input {
  padding: 8px 12px;
  border: 1px solid #e5e5e5;
  border-radius: 6px;
  background: #fff;
  color: #666;
  outline: none;
  font-size: 13px;
}

.filter-select {
  min-width: 120px;
  cursor: pointer;
}

.category-input {
  width: 150px;
  min-width: 0;
}

.filter-select:focus,
.category-input:focus {
  border-color: #7ca795;
}

.reset-button {
  padding: 8px 12px;
  border: none;
  border-radius: 6px;
  background: transparent;
  color: #888;
  font-size: 13px;
  cursor: pointer;
}

.reset-button:hover {
  background: #f4f4f4;
  color: #397c65;
}

.reset-button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.filter-select:disabled,
.category-input:disabled,
.search-input:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 新建和编辑任务表单 */
.create-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 30px;
  padding: 24px;
  border: 1px solid #eaeaea;
  border-radius: 10px;
  background: #fff;
}

.create-form h2 {
  margin: 0 0 4px;
  color: #303030;
  font-size: 17px;
  font-weight: 600;
}

.form-group {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.form-group label {
  color: #555;
  font-size: 13px;
  font-weight: 500;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  box-sizing: border-box;
  padding: 11px 12px;
  border: 1px solid #e2e2e2;
  border-radius: 7px;
  background: #fff;
  color: #333;
  font: inherit;
  font-size: 13px;
  outline: none;
}

.form-group textarea {
  resize: vertical;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  border-color: #7ca795;
}

.form-group input:disabled,
.form-group textarea:disabled,
.form-group select:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-error {
  margin: 0;
  color: #c66b64;
  font-size: 13px;
}

.update-error {
  margin: 0 0 16px;
  color: #c66b64;
  font-size: 13px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.cancel-button,
.submit-button {
  padding: 10px 18px;
  border-radius: 7px;
  font-size: 13px;
  cursor: pointer;
}

.cancel-button {
  border: 1px solid #ddd;
  background: #fff;
  color: #666;
}

.submit-button {
  border: 1px solid #397c65;
  background: #397c65;
  color: #fff;
}

.submit-button:hover {
  background: #306b57;
}

.form-actions button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 任务列表 */
.list-heading {
  display: flex;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 1px solid #eaeaea;
  color: #999;
  font-size: 12px;
}

.task-row {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 22px 4px;
  border-bottom: 1px solid #efefef;
}

/* 任务完成按钮 */
.task-indicator {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 20px;
  height: 20px;
  box-sizing: border-box;
  margin-top: 2px;
  padding: 0;
  border: 1.5px solid #c6c9c6;
  border-radius: 50%;
  background: transparent;
  color: #fff;
  font-size: 12px;
  cursor: pointer;
}

.task-indicator:hover {
  border-color: #46866d;
}

.task-indicator.completed {
  background: #46866d;
  border-color: #46866d;
}

.task-indicator:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 任务信息 */
.task-info {
  flex: 1;
  min-width: 0;
}

.task-info h3 {
  margin: 0 0 6px;
  color: #303030;
  font-size: 14px;
  font-weight: 600;
  line-height: 1.5;
}

.task-info h3.done {
  color: #aaa;
  text-decoration: line-through;
}

.task-title-button {
  padding: 0;
  border: none;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  overflow-wrap: anywhere;
  cursor: pointer;
}

.task-title-button:hover {
  color: #397c65;
}

.task-title-button:disabled {
  cursor: not-allowed;
}

.task-info h3.done .task-title-button {
  text-decoration: line-through;
}

.task-info p {
  margin: 0 0 10px;
  color: #898989;
  font-size: 13px;
  line-height: 1.6;
  overflow-wrap: anywhere;
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  font-size: 12px;
  color: #999;
}

.meta-separator {
  color: #ccc;
}

.priority-1 {
  color: #c66b64;
}

.priority-2 {
  color: #b18b4b;
}

.priority-3 {
  color: #999;
}

/* 任务操作 */
.task-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  min-width: 100px;
}

.task-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-button,
.edit-button,
.delete-button {
  padding: 5px 12px;
  border: 1px solid #e2e2e2;
  border-radius: 5px;
  background: #fff;
  color: #666;
  font-size: 12px;
  white-space: nowrap;
  cursor: pointer;
}

.detail-button:hover,
.edit-button:hover {
  border-color: #7ca795;
  color: #397c65;
}

.delete-button {
  color: #999;
}

.delete-button:hover {
  border-color: #c66b64;
  color: #c66b64;
  background: #fff7f6;
}

.detail-button:disabled,
.edit-button:disabled,
.delete-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 任务状态 */
.status-select {
  padding: 4px 8px;
  border: 1px solid #eaeaea;
  border-radius: 5px;
  background: transparent;
  font-size: 12px;
  cursor: pointer;
}

.status-select:focus {
  outline: none;
  border-color: #7ca795;
}

.status-select:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.status-0 {
  color: #a08b5b;
}

.status-1 {
  color: #587eab;
}

.status-2 {
  color: #48866c;
}

.task-side time,
.no-date {
  color: #aaa;
  font-size: 12px;
}

/* 加载和错误状态 */
.feedback {
  padding: 60px 15px;
  color: #999;
  font-size: 14px;
  text-align: center;
}

.feedback p {
  margin-bottom: 12px;
}

.feedback button {
  padding: 8px 14px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
}

/* 分页区域 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 18px;
  padding-top: 24px;
}

.pagination-info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  color: #999;
  font-size: 12px;
}

.page-size-select {
  padding: 7px 9px;
  border: 1px solid #e5e5e5;
  border-radius: 6px;
  background: #fff;
  color: #666;
  font-size: 12px;
  outline: none;
  cursor: pointer;
}

.page-size-select:focus {
  border-color: #7ca795;
}

.page-size-select:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.pagination-controls {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.page-button {
  min-width: 32px;
  padding: 7px 10px;
  border: 1px solid #e5e5e5;
  border-radius: 6px;
  background: #fff;
  color: #666;
  font-size: 12px;
  white-space: nowrap;
  cursor: pointer;
}

.page-button:hover:not(:disabled) {
  border-color: #7ca795;
  color: #397c65;
}

.page-button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.page-button.active {
  border-color: #397c65;
  background: #397c65;
  color: #fff;
  opacity: 1;
  cursor: default;
}

.page-summary {
  margin-left: 6px;
  color: #999;
  font-size: 12px;
  white-space: nowrap;
}

/* 移动端适配 */
@media (max-width: 720px) {
  .workspace {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
    overflow: visible;
  }

  .sidebar {
    width: 100%;
    height: auto;
    padding: 18px 14px;
    border-right: none;
    border-bottom: 1px solid #eee;
    overflow: visible;
  }

  .nav-group {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 6px;
  }

  .nav-heading {
    width: 100%;
    margin-bottom: 6px;
  }

  .nav-item {
    width: auto;
    gap: 12px;
    padding: 9px 12px;
  }

  .main-content {
    overflow: visible;
  }

  .content-inner {
    padding: 32px 20px 60px;
  }

  .page-header h1 {
    font-size: 24px;
  }

  .toolbar {
    flex-wrap: wrap;
  }

  .search-input {
    flex-basis: 100%;
  }

  .filter-bar {
    gap: 8px;
  }

  .category-input {
    flex: 1;
  }

  .form-row {
    flex-direction: column;
  }

  .task-side {
    min-width: 75px;
  }

  .task-actions {
    max-width: 130px;
    flex-wrap: wrap;
    justify-content: flex-end;
  }

  .pagination {
    flex-direction: column;
    align-items: flex-start;
  }

  .pagination-controls {
    width: 100%;
  }
}
</style>
