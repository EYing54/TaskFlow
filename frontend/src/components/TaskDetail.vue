<template>
  <dialog
    ref="dialog"
    class="detail-dialog"
    aria-labelledby="detail-heading"
    @close="emit('close')"
  >
    <div class="detail-header">
      <h2 id="detail-heading">任务详情</h2>

      <button
        type="button"
        class="close-button"
        aria-label="关闭任务详情"
        @click="closeDetail"
      >
        ×
      </button>
    </div>

    <div v-if="loading" class="feedback">正在加载任务详情...</div>

    <div v-else-if="errorMessage" class="feedback">
      <p>{{ errorMessage }}</p>

      <button type="button" class="retry-button" @click="loadTask">
        重新加载
      </button>
    </div>

    <div v-else-if="task" class="detail-content">
      <h3 class="task-title">{{ task.title }}</h3>

      <div class="description-section">
        <h4>任务描述</h4>

        <p class="task-description">
          {{ task.description || "暂无任务描述" }}
        </p>
      </div>

      <dl class="detail-grid">
        <div class="detail-item">
          <dt>任务状态</dt>

          <dd :class="'status-' + task.status">
            {{ statusLabels[task.status] || "未知状态" }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>优先级</dt>

          <dd :class="'priority-' + task.priority">
            {{ priorityLabels[task.priority] || "未知优先级" }}
          </dd>
        </div>

        <div class="detail-item">
          <dt>任务分类</dt>
          <dd>{{ task.category || "未分类" }}</dd>
        </div>

        <div class="detail-item">
          <dt>截止日期</dt>
          <dd>{{ task.dueDate || "无截止日期" }}</dd>
        </div>

        <div class="detail-item">
          <dt>任务来源</dt>
          <dd>{{ sourceLabels[task.source] || "未知来源" }}</dd>
        </div>

        <div class="detail-item">
          <dt>任务编号</dt>
          <dd>{{ task.id }}</dd>
        </div>

        <div class="detail-item">
          <dt>创建时间</dt>
          <dd>{{ formatDateTime(task.createTime) }}</dd>
        </div>

        <div class="detail-item">
          <dt>更新时间</dt>
          <dd>{{ formatDateTime(task.updateTime) }}</dd>
        </div>
      </dl>
    </div>

    <div class="detail-footer">
      <button type="button" class="confirm-button" @click="closeDetail">
        关闭
      </button>
    </div>
  </dialog>
</template>

<script setup>
import { ref, onMounted } from "vue";
import request from "../utils/request";

const props = defineProps({
  taskId: {
    type: [Number, String],
    required: true,
  },
});

const emit = defineEmits(["close"]);

const dialog = ref(null);
const task = ref(null);
const loading = ref(true);
const errorMessage = ref("");

const statusLabels = {
  0: "待办",
  1: "进行中",
  2: "已完成",
};

const priorityLabels = {
  1: "高优先级",
  2: "中优先级",
  3: "低优先级",
};

const sourceLabels = {
  1: "手动创建",
  2: "AI生成",
};

// 格式化日期时间
const formatDateTime = (value) => {
  if (!value) {
    return "暂无记录";
  }

  return String(value).replace("T", " ").slice(0, 19);
};

// 查询任务详情
const loadTask = async () => {
  loading.value = true;
  errorMessage.value = "";

  try {
    const response = await request.get(`/api/tasks/${props.taskId}`);

    task.value = response.data;
  } catch (error) {
    task.value = null;

    errorMessage.value = error.response?.data?.message || "任务详情加载失败";
  } finally {
    loading.value = false;
  }
};

// 关闭详情弹窗
const closeDetail = () => {
  dialog.value?.close();
};

onMounted(() => {
  dialog.value.showModal();

  loadTask();
});
</script>

<style scoped>
.detail-dialog {
  width: 520px;
  max-width: calc(100vw - 40px);
  max-height: calc(100dvh - 48px);
  box-sizing: border-box;
  padding: 28px;
  overflow-y: auto;
  border: 1px solid #e5e5e5;
  border-radius: 12px;
  background: #fff;
  color: #303030;
}

.detail-dialog::backdrop {
  background: rgb(0 0 0 / 30%);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 18px;
  border-bottom: 1px solid #eee;
}

.detail-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
}

.close-button {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  padding: 0;
  border: none;
  border-radius: 5px;
  background: transparent;
  color: #999;
  font-size: 24px;
  line-height: 1;
  cursor: pointer;
}

.close-button:hover {
  background: #f2f2f2;
  color: #333;
}

.detail-content {
  padding: 24px 0;
}

.task-title {
  margin: 0 0 24px;
  font-size: 21px;
  font-weight: 600;
  line-height: 1.5;
  overflow-wrap: anywhere;
}

.description-section {
  margin-bottom: 28px;
}

.description-section h4 {
  margin: 0 0 10px;
  color: #999;
  font-size: 12px;
  font-weight: 500;
}

.task-description {
  margin: 0;
  color: #555;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px 20px;
  margin: 0;
}

.detail-item dt {
  margin-bottom: 8px;
  color: #999;
  font-size: 12px;
}

.detail-item dd {
  margin: 0;
  color: #444;
  font-size: 13px;
  overflow-wrap: anywhere;
}

.detail-item .status-0 {
  color: #a08b5b;
}

.detail-item .status-1 {
  color: #587eab;
}

.detail-item .status-2 {
  color: #48866c;
}

.detail-item .priority-1 {
  color: #c66b64;
}

.detail-item .priority-2 {
  color: #b18b4b;
}

.detail-item .priority-3 {
  color: #999;
}

.feedback {
  padding: 40px 0;
  color: #999;
  font-size: 14px;
  text-align: center;
}

.retry-button {
  padding: 8px 14px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  color: #666;
  cursor: pointer;
}

.detail-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 18px;
  border-top: 1px solid #eee;
}

.confirm-button {
  padding: 10px 22px;
  border: none;
  border-radius: 6px;
  background: #397c65;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
}

.confirm-button:hover {
  background: #306b57;
}

@media (max-width: 480px) {
  .detail-dialog {
    padding: 20px;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
