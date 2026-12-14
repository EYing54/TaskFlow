import request from "../utils/request";

// 查询全部任务
export const getTasks = (params = {}) => {
  return request.get("/api/tasks", {
    params,
  });
};

// 根据条件分页查询任务
export const getTaskPage = (params = {}) => {
  return request.get("/api/tasks/page", {
    params,
  });
};

// 查询任务详情
export const getTaskDetail = (taskId) => {
  return request.get(`/api/tasks/${taskId}`);
};

// 创建任务
export const createTask = (task) => {
  return request.post("/api/tasks", task);
};

// 编辑任务
export const updateTask = (taskId, task) => {
  return request.put(`/api/tasks/${taskId}`, task);
};

// 修改任务状态
export const updateTaskStatus = (taskId, status) => {
  return request.patch(`/api/tasks/${taskId}/status`, {
    status,
  });
};

// 删除任务
export const deleteTask = (taskId) => {
  return request.delete(`/api/tasks/${taskId}`);
};
