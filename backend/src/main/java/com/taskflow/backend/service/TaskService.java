package com.taskflow.backend.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.taskflow.backend.constants.TaskConstants;
import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.TaskPageResponse;
import com.taskflow.backend.dto.TaskResponse;
import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.exception.BusinessException;
import com.taskflow.backend.mapper.TaskMapper;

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

        query.orderByDesc(Task::getCreateTime)
                .orderByDesc(Task::getId);

        Page<Task> pageRequest = new Page<>(page, size);

        Page<Task> result = taskMapper.selectPage(
                pageRequest,
                query);

        List<TaskResponse> records = result.getRecords()
                .stream()
                .map(TaskResponse::from)
                .toList();

        return new TaskPageResponse(
                records,
                result.getTotal(),
                result.getCurrent(),
                result.getSize(),
                result.getPages(),
                getTaskCounts(userId));
    }

    /**
     * 统计用户全部任务及各状态任务数量
     */
    public Map<String, Long> getTaskCounts(Long userId) {

        Map<String, Long> counts = new LinkedHashMap<>();

        counts.put(TaskConstants.COUNT_ALL, 0L);

        counts.put(
                String.valueOf(TaskConstants.STATUS_TODO),
                0L);

        counts.put(
                String.valueOf(TaskConstants.STATUS_IN_PROGRESS),
                0L);

        counts.put(
                String.valueOf(TaskConstants.STATUS_DONE),
                0L);

        List<Map<String, Object>> rows = taskMapper.countByStatus(userId);

        long total = 0;

        for (Map<String, Object> row : rows) {

            long count = ((Number) row.get("cnt")).longValue();

            total += count;

            Object statusValue = row.get("status");

            if (statusValue instanceof Number number) {

                int status = number.intValue();

                if (status >= TaskConstants.STATUS_TODO
                        && status <= TaskConstants.STATUS_DONE) {

                    counts.put(
                            String.valueOf(status),
                            count);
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
     * 查询并锁定需要修改的任务
     */
    private Task getTaskForUpdate(
            Long userId,
            Long taskId) {

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId)
                .last("FOR UPDATE");

        return taskMapper.selectOne(query);
    }

    /**
     * 创建任务
     */
    @Transactional
    public Task createTask(
            Long userId,
            CreateTaskRequest request) {

        Task task = new Task();

        task.setUserId(userId);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());

        task.setPriority(
                request.priority() == null
                        ? TaskConstants.PRIORITY_MEDIUM
                        : request.priority());

        task.setStatus(TaskConstants.STATUS_TODO);

        task.setCategory(
                request.category() == null
                        || request.category().isBlank()
                                ? TaskConstants.DEFAULT_CATEGORY
                                : request.category().trim());

        task.setDueDate(request.dueDate());
        task.setSource(TaskConstants.SOURCE_MANUAL);

        // 检查数据库插入结果
        int affectedRows = taskMapper.insert(task);

        if (affectedRows != 1 || task.getId() == null) {
            throw new IllegalStateException("任务创建失败");
        }

        // 获取数据库生成的完整任务信息
        Task createdTask = getTaskById(
                userId,
                task.getId());

        if (createdTask == null) {
            throw new IllegalStateException(
                    "无法查询已创建的任务");
        }

        return createdTask;
    }

    /**
     * 编辑任务
     */
    @Transactional
    public boolean updateTask(
            Long userId,
            Long taskId,
            UpdateTaskRequest request) {

        Task task = getTaskForUpdate(userId, taskId);

        if (task == null) {
            return false;
        }

        // 禁止设置新的过去日期
        if (request.dueDate() != null
                && request.dueDate().isBefore(LocalDate.now())
                && !request.dueDate().equals(task.getDueDate())) {

            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "截止日期不能早于今天");
        }

        String title = request.title().trim();

        String description = request.description();

        Integer priority = request.priority() == null
                ? task.getPriority()
                : request.priority();

        String category = request.category() == null
                || request.category().isBlank()
                        ? task.getCategory()
                        : request.category().trim();

        LocalDate dueDate = request.dueDate();

        // 内容没有变化时直接返回成功
        boolean unchanged = Objects.equals(task.getTitle(), title)
                && Objects.equals(
                        task.getDescription(),
                        description)
                && Objects.equals(
                        task.getPriority(),
                        priority)
                && Objects.equals(
                        task.getCategory(),
                        category)
                && Objects.equals(
                        task.getDueDate(),
                        dueDate);

        if (unchanged) {
            return true;
        }

        LambdaUpdateWrapper<Task> update = new LambdaUpdateWrapper<>();

        update.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId)
                .set(Task::getTitle, title)
                .set(Task::getDescription, description)
                .set(Task::getPriority, priority)
                .set(Task::getCategory, category)
                .set(Task::getDueDate, dueDate);

        int affectedRows = taskMapper.update(null, update);

        if (affectedRows != 1) {
            throw new IllegalStateException("任务更新失败");
        }

        return true;
    }

    /**
     * 修改任务状态
     */
    @Transactional
    public boolean updateTaskStatus(
            Long userId,
            Long taskId,
            Integer status) {

        Task task = getTaskForUpdate(userId, taskId);

        if (task == null) {
            return false;
        }

        // 相同状态不需要重复写入数据库
        if (Objects.equals(task.getStatus(), status)) {
            return true;
        }

        LambdaUpdateWrapper<Task> update = new LambdaUpdateWrapper<>();

        update.eq(Task::getId, taskId)
                .eq(Task::getUserId, userId)
                .set(Task::getStatus, status);

        if (taskMapper.update(null, update) != 1) {
            throw new IllegalStateException(
                    "任务状态更新失败");
        }

        return true;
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