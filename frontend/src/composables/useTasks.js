import { ref, computed, onMounted, onBeforeUnmount } from "vue";

import * as taskApi from "../api/task";

import {
  TASK_PRIORITY,
  DEFAULT_TASK_CATEGORY,
  DEFAULT_PAGE_SIZE,
  TASK_SEARCH_DELAY,
} from "../constants/task";

export function useTasks() {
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
  const pageSize = ref(DEFAULT_PAGE_SIZE);
  const total = ref(0);
  const totalPages = ref(0);

  // 全局任务数量
  const taskCounts = ref({
    all: 0,
    0: 0,
    1: 0,
    2: 0,
  });

  // 请求控制
  let searchTimer = null;
  let requestVersion = 0;
  let disposed = false;

  // 任务修改状态
  const updatingTaskId = ref(null);
  const deletingTaskId = ref(null);
  const updateError = ref("");

  // 任务详情
  const detailTaskId = ref(null);

  // 新建与编辑表单状态
  const showCreate = ref(false);
  const savingTask = ref(false);
  const createError = ref("");
  const editingTaskId = ref(null);
  const originalDueDate = ref("");

  // 操作反馈
  const notification = ref(null);

  // 显示操作成功提示
  const notify = (message) => {
    if (disposed) {
      return;
    }

    notification.value = {
      message,
    };
  };

  // 关闭操作提示
  const dismissNotification = () => {
    notification.value = null;
  };

  // 是否正在执行修改操作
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

  // 创建空任务表单
  const createEmptyTask = () => ({
    title: "",
    description: "",
    priority: TASK_PRIORITY.MEDIUM,
    category: DEFAULT_TASK_CATEGORY,
    dueDate: "",
  });

  const newTask = ref(createEmptyTask());

  // 获取本地日期字符串
  const getToday = () => {
    const today = new Date();

    return [
      today.getFullYear(),
      String(today.getMonth() + 1).padStart(2, "0"),
      String(today.getDate()).padStart(2, "0"),
    ].join("-");
  };

  const minDueDate = ref(getToday());

  // 允许编辑时保留原有的逾期日期
  const taskDateMin = computed(() => {
    const isKeepingExistingOverdueDate =
      originalDueDate.value !== "" &&
      originalDueDate.value < minDueDate.value &&
      newTask.value.dueDate === originalDueDate.value;

    return isKeepingExistingOverdueDate
      ? originalDueDate.value
      : minDueDate.value;
  });

  // 分页至少显示一页
  const displayPages = computed(() => Math.max(1, totalPages.value));

  // 当前页第一条记录
  const firstRecord = computed(() => {
    if (total.value === 0 || tasks.value.length === 0) {
      return 0;
    }

    return (currentPage.value - 1) * pageSize.value + 1;
  });

  // 当前页最后一条记录
  const lastRecord = computed(() => {
    if (total.value === 0 || tasks.value.length === 0) {
      return 0;
    }

    return Math.min(
      (currentPage.value - 1) * pageSize.value + tasks.value.length,
      total.value,
    );
  });

  // 构造分页查询参数
  const buildQueryParams = () => ({
    page: currentPage.value,
    size: pageSize.value,
    keyword: keyword.value.trim() || undefined,

    status:
      currentStatus.value === "all" ? undefined : Number(currentStatus.value),

    priority:
      currentPriority.value === "" ? undefined : Number(currentPriority.value),

    category: currentCategory.value.trim() || undefined,
  });

  // 清除搜索定时器
  const clearSearchTimer = () => {
    if (searchTimer !== null) {
      clearTimeout(searchTimer);

      searchTimer = null;
    }
  };

  // 查询任务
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

        // 忽略已经失效的请求
        if (disposed || version !== requestVersion) {
          return;
        }

        const data = response.data;
        const lastPage = Math.max(1, data.pages);

        // 删除最后一页任务后的页码回退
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

    requestVersion++;

    currentPage.value = 1;
    loading.value = true;
    errorMessage.value = "";

    searchTimer = setTimeout(() => {
      searchTimer = null;

      loadTasks();
    }, TASK_SEARCH_DELAY);
  };

  // 应用筛选条件
  const applyFilters = () => {
    if (isMutating.value) {
      return;
    }

    currentPage.value = 1;

    loadTasks();
  };

  // 切换任务状态
  const changeStatus = (status) => {
    if (isMutating.value || currentStatus.value === status) {
      return;
    }

    currentStatus.value = status;

    applyFilters();
  };

  // 重置筛选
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
  const changePageSize = (size) => {
    if (taskBusy.value || pageSize.value === size) {
      return;
    }

    pageSize.value = size;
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

  // 重置任务表单
  const resetTaskForm = () => {
    editingTaskId.value = null;
    originalDueDate.value = "";
    newTask.value = createEmptyTask();
    createError.value = "";
  };

  // 关闭表单
  const closeTaskForm = () => {
    showCreate.value = false;

    resetTaskForm();
  };

  // 打开或收起表单
  const toggleTaskForm = () => {
    if (taskBusy.value) {
      return;
    }

    if (showCreate.value) {
      closeTaskForm();

      return;
    }

    minDueDate.value = getToday();

    resetTaskForm();

    showCreate.value = true;
  };

  // 打开编辑表单
  const openEdit = (task) => {
    if (taskBusy.value) {
      return;
    }

    minDueDate.value = getToday();

    editingTaskId.value = task.id;
    originalDueDate.value = task.dueDate || "";

    newTask.value = {
      title: task.title || "",
      description: task.description || "",

      priority: task.priority ?? TASK_PRIORITY.MEDIUM,

      category: task.category || DEFAULT_TASK_CATEGORY,

      dueDate: task.dueDate || "",
    };

    createError.value = "";
    updateError.value = "";
    showCreate.value = true;
  };

  // 新建或编辑任务
  const saveTask = async () => {
    if (disposed || taskBusy.value) {
      return;
    }

    createError.value = "";
    updateError.value = "";

    if (!newTask.value.title.trim()) {
      createError.value = "任务标题不能为空";

      return;
    }

    const isCreating = editingTaskId.value === null;

    const payload = {
      title: newTask.value.title.trim(),
      description: newTask.value.description,
      priority: newTask.value.priority,

      category: newTask.value.category.trim() || DEFAULT_TASK_CATEGORY,

      dueDate: newTask.value.dueDate || null,
    };

    savingTask.value = true;

    try {
      if (isCreating) {
        await taskApi.createTask(payload);

        currentPage.value = 1;
      } else {
        await taskApi.updateTask(editingTaskId.value, payload);
      }

      closeTaskForm();

      await loadTasks();

      notify(isCreating ? "任务已创建" : "任务修改已保存");
    } catch (error) {
      createError.value = error.response?.data?.message || "保存任务失败";
    } finally {
      savingTask.value = false;
    }
  };

  // 修改任务状态
  const updateTaskStatus = async (taskId, status) => {
    if (disposed || taskBusy.value) {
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

      await loadTasks();

      notify("任务状态已更新");
    } catch (error) {
      updateError.value = error.response?.data?.message || "任务状态修改失败";

      await loadTasks();
    } finally {
      updatingTaskId.value = null;
    }
  };

  // 执行删除任务
  const deleteTask = async (task) => {
    if (disposed || taskBusy.value || !task) {
      return;
    }

    updateError.value = "";
    deletingTaskId.value = task.id;

    try {
      await taskApi.deleteTask(task.id);

      if (editingTaskId.value === task.id) {
        closeTaskForm();
      }

      await loadTasks();

      notify("任务已删除");
    } catch (error) {
      updateError.value = error.response?.data?.message || "任务删除失败";
    } finally {
      deletingTaskId.value = null;
    }
  };

  // 生命周期
  onMounted(loadTasks);

  onBeforeUnmount(() => {
    disposed = true;

    clearSearchTimer();

    requestVersion++;
  });

  // 对页面公开的状态和操作
  return {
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
  };
}
