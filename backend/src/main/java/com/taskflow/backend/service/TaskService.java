package com.taskflow.backend.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.TaskPageResponse;
import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.mapper.TaskMapper;
import com.taskflow.backend.constants.TaskConstants;

@Service
public class TaskService {

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    /**
     * 查询用户的全部任务
     */
    public List<Task> getTasksByUserId(Long userId) {

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getUserId, userId)
                .orderByDesc(Task::getCreateTime)
                .orderByDesc(Task::getId);

        return taskMapper.selectList(query);
    }

    /**
     * 根据条件分页查询任务
     */
    @Transactional(readOnly = true)
    public TaskPageResponse getTaskPage(
            Long userId,
            int page,
            int size,
            String keyword,
            Integer status,
            Integer priority,
            String category) {

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        // 用户归属校验
        query.eq(Task::getUserId, userId);

        // 搜索任务标题和描述
        if (keyword != null && !keyword.isBlank()) {

            String search = keyword.trim();

            query.and(condition -> condition
                    .like(Task::getTitle, search)
                    .or()
                    .like(Task::getDescription, search));
        }

        // 任务状态筛选
        if (status != null) {
            query.eq(Task::getStatus, status);
        }

        // 优先级筛选
        if (priority != null) {
            query.eq(Task::getPriority, priority);
        }

        // 任务分类筛选
        if (category != null && !category.isBlank()) {
            query.eq(Task::getCategory, category.trim());
        }

        // 按创建时间及任务ID倒序排列
        query.orderByDesc(Task::getCreateTime)
                .orderByDesc(Task::getId);

        Page<Task> pageRequest = new Page<>(page, size);

        Page<Task> result = taskMapper.selectPage(
                pageRequest,
                query);

        return new TaskPageResponse(
                result.getRecords(),
                result.getTotal(),
                result.getCurrent(),
                result.getSize(),
                result.getPages(),
                getTaskCounts(userId));
    }

    /**
     * 统计用户的全部任务及各状态任务数量
     */
    public Map<String, Long> getTaskCounts(Long userId) {

        Map<String, Long> counts = new LinkedHashMap<>();

        counts.put(TaskConstants.COUNT_ALL, 0L);
        counts.put(String.valueOf(TaskConstants.STATUS_TODO), 0L);
        counts.put(String.valueOf(TaskConstants.STATUS_IN_PROGRESS), 0L);
        counts.put(String.valueOf(TaskConstants.STATUS_DONE), 0L);

        List<Map<String, Object>> rows = taskMapper.countByStatus(userId);

        long total = 0;

        for (Map<String, Object> row : rows) {

            long count = ((Number) row.get("cnt")).longValue();

            total += count;

            Object statusValue = row.get("status");

            if (statusValue instanceof Number number) {

                int status = number.intValue();

                if (status >= TaskConstants.STATUS_TODO && status <= TaskConstants.STATUS_DONE) {
                    counts.put(String.valueOf(status), count);
                }
            }
        }

        counts.put(TaskConstants.COUNT_ALL, total);

        return counts;
    }

    /**
     * 查询指定用户的任务详情
     */
    public Task getTaskById(Long userId, Long taskId) {

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId);

        return taskMapper.selectOne(query);
    }

    /**
     * 创建任务
     */
    public Task createTask(Long userId, CreateTaskRequest request) {

        Task task = new Task();

        task.setUserId(userId);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());

        task.setPriority(
                request.priority() == null ? TaskConstants.PRIORITY_MEDIUM : request.priority());

        task.setStatus(TaskConstants.STATUS_TODO);

        task.setCategory(
                request.category() == null || request.category().isBlank()
                        ? TaskConstants.DEFAULT_CATEGORY
                        : request.category().trim());

        task.setDueDate(request.dueDate());
        task.setSource(TaskConstants.SOURCE_MANUAL);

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

        Task task = getTaskById(userId, taskId);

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
                        request.priority() == null
                                ? task.getPriority()
                                : request.priority())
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
    public boolean updateTaskStatus(
            Long userId,
            Long taskId,
            Integer status) {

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