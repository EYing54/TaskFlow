<template>
  <form
    class="task-form md-card md-card--outlined"
    @submit.prevent="emit('save')"
  >
    <h2 class="form-title md-title-large">
      {{ editing ? "编辑任务" : "创建任务" }}
    </h2>

    <!-- 任务标题 -->
    <div class="md-field">
      <label for="task-title" class="md-field__label"> 任务标题 </label>

      <input
        id="task-title"
        :value="task.title"
        type="text"
        class="md-field__control"
        placeholder="输入任务标题"
        maxlength="100"
        :disabled="saving"
        required
        @input="updateField('title', $event.target.value)"
      />
    </div>

    <!-- 任务描述 -->
    <div class="md-field">
      <label for="task-description" class="md-field__label"> 任务描述 </label>

      <textarea
        id="task-description"
        :value="task.description"
        class="md-field__control"
        placeholder="添加任务描述（可选）"
        maxlength="2000"
        rows="3"
        :disabled="saving"
        @input="updateField('description', $event.target.value)"
      ></textarea>
    </div>

    <div class="form-row">
      <!-- 任务优先级 -->
      <div class="md-field">
        <label for="task-priority" class="md-field__label"> 优先级 </label>

        <select
          id="task-priority"
          :value="task.priority"
          class="md-field__control"
          :disabled="saving"
          @change="updateField('priority', Number($event.target.value))"
        >
          <option
            v-for="(label, value) in TASK_PRIORITY_LABELS"
            :key="value"
            :value="Number(value)"
          >
            {{ label }}
          </option>
        </select>
      </div>

      <!-- 任务分类 -->
      <div class="md-field">
        <label for="task-category" class="md-field__label"> 分类 </label>

        <input
          id="task-category"
          :value="task.category"
          type="text"
          class="md-field__control"
          placeholder="例如：学习"
          maxlength="30"
          :disabled="saving"
          @input="updateField('category', $event.target.value)"
        />
      </div>
    </div>

    <!-- 截止日期 -->
    <div class="md-field">
      <label for="task-date" class="md-field__label"> 截止日期 </label>

      <input
        id="task-date"
        :value="task.dueDate"
        type="date"
        class="md-field__control"
        :min="minDate"
        :disabled="saving"
        @input="updateField('dueDate', $event.target.value)"
      />
    </div>

    <!-- 错误提示 -->
    <p v-if="errorMessage" class="form-error md-body-small" role="alert">
      {{ errorMessage }}
    </p>

    <!-- 表单操作 -->
    <div class="form-actions">
      <button
        type="button"
        class="md-button md-button--text"
        :disabled="busy"
        @click="emit('cancel')"
      >
        取消
      </button>

      <button
        type="submit"
        class="md-button md-button--filled"
        :disabled="busy"
      >
        {{ saving ? "保存中..." : editing ? "保存修改" : "确认创建" }}
      </button>
    </div>
  </form>
</template>

<script setup>
import { TASK_PRIORITY_LABELS } from "../../constants/task";

const task = defineModel({
  type: Object,
  required: true,
});

defineProps({
  editing: {
    type: Boolean,
    default: false,
  },

  saving: {
    type: Boolean,
    default: false,
  },

  busy: {
    type: Boolean,
    default: false,
  },

  minDate: {
    type: String,
    default: "",
  },

  errorMessage: {
    type: String,
    default: "",
  },
});

const emit = defineEmits(["save", "cancel"]);

// 更新表单字段
const updateField = (field, value) => {
  task.value = {
    ...task.value,
    [field]: value,
  };
};
</script>

<style scoped>
.task-form {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-5);

  margin-bottom: var(--app-spacing-8);
}

.form-title {
  margin: 0;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--app-spacing-4);
}

.form-error {
  margin: 0;
  color: var(--md-sys-color-error);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--app-spacing-2);
}

@media (max-width: 720px) {
  .task-form {
    padding: var(--app-spacing-4);
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
