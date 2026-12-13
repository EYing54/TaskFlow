package com.taskflow.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.mapper.TaskMapper;

@Service
public class TaskService {

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public List<Task> getTasksByUserId(Long userId) {
        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getUserId, userId)
                .orderByDesc(Task::getCreateTime);

        return taskMapper.selectList(query);
    }

    public Task createTask(Long userId, CreateTaskRequest request) {
        Task task = new Task();

        task.setUserId(userId);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPriority(request.priority() == null ? 2 : request.priority());
        task.setStatus(0);
        task.setCategory(request.category() == null || request.category().isBlank()
                ? "学习"
                : request.category().trim());
        task.setDueDate(request.dueDate());
        task.setSource(1);

        taskMapper.insert(task);

        return task;
    }

    /**
     * 编辑任务
     */
    public boolean updateTask(
            Long userId,
            Long taskId,
            UpdateTaskRequest request) {

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId);

        Task task = taskMapper.selectOne(query);

        if (task == null) {
            return false;
        }

        // 检查截止日期是否为新设置的过去日期
        if (request.dueDate() != null
                && request.dueDate().isBefore(LocalDate.now())
                && !request.dueDate().equals(task.getDueDate())) {

            throw new IllegalArgumentException("截止日期不能早于今天");
        }

        LambdaUpdateWrapper<Task> update = new LambdaUpdateWrapper<>();

        update.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId)
                .set(Task::getTitle, request.title().trim())
                .set(Task::getDescription, request.description())
                .set(Task::getPriority,
                        request.priority() == null ? task.getPriority() : request.priority())
                .set(Task::getCategory,
                        request.category() == null || request.category().isBlank()
                                ? task.getCategory()
                                : request.category().trim())
                .set(Task::getDueDate, request.dueDate());

        taskMapper.update(null, update);

        return true;
    }

    /**
     * 修改任务状态
     */
    public boolean updateTaskStatus(Long userId, Long taskId, Integer status) {
        LambdaUpdateWrapper<Task> update = new LambdaUpdateWrapper<>();

        update.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId)
                .set(Task::getStatus, status);

        return taskMapper.update(null, update) > 0;
    }

    /**
     * 删除指定用户的任务
     */
    public boolean deleteTask(Long userId, Long taskId) {
        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId);

        return taskMapper.delete(query) > 0;
    }
}