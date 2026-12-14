package com.taskflow.backend.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskflow.backend.dto.StatisticsResponse;
import com.taskflow.backend.dto.StatisticsResponse.CategoryCount;
import com.taskflow.backend.dto.StatisticsResponse.PriorityCount;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.mapper.TaskMapper;

@Service
public class StatisticsService {

    private final TaskMapper taskMapper;
    private final TaskService taskService;

    public StatisticsService(
            TaskMapper taskMapper,
            TaskService taskService) {

        this.taskMapper = taskMapper;
        this.taskService = taskService;
    }

    /**
     * 获取统计看板数据
     */
    @Transactional(readOnly = true)
    public StatisticsResponse getOverview(Long userId) {

        Map<String, Long> counts = taskService.getTaskCounts(userId);

        long total = counts.get("all");
        long todo = counts.get("0");
        long inProgress = counts.get("1");
        long done = counts.get("2");

        // 计算任务完成率，保留一位小数
        double rate = total == 0
                ? 0.0
                : Math.round(done * 1000.0 / total) / 10.0;

        return new StatisticsResponse(
                total,
                todo,
                inProgress,
                done,
                rate,
                getPriorityDistribution(userId),
                getCategoryDistribution(userId),
                getDueSoonTasks(userId));
    }

    /**
     * 获取任务优先级分布
     */
    private List<PriorityCount> getPriorityDistribution(Long userId) {

        List<Map<String, Object>> rows = taskMapper.countByPriority(userId);

        Map<Integer, Long> counts = new LinkedHashMap<>();

        for (Map<String, Object> row : rows) {

            Object priorityValue = row.get("priority");

            if (priorityValue instanceof Number number) {

                int priority = number.intValue();

                long count = ((Number) row.get("cnt")).longValue();

                counts.put(priority, count);
            }
        }

        // 保证高、中、低三个优先级始终存在
        return IntStream.rangeClosed(1, 3)
                .mapToObj(priority -> new PriorityCount(
                        priority,
                        counts.getOrDefault(priority, 0L)))
                .toList();
    }

    /**
     * 获取任务分类分布
     */
    private List<CategoryCount> getCategoryDistribution(Long userId) {

        return taskMapper.countByCategory(userId)
                .stream()
                .map(row -> new CategoryCount(
                        (String) row.get("category"),
                        ((Number) row.get("cnt")).longValue()))
                .toList();
    }

    /**
     * 查询未来7天内即将到期的未完成任务
     */
    private List<Task> getDueSoonTasks(Long userId) {

        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(7);

        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<>();

        query.eq(Task::getUserId, userId)
                .ne(Task::getStatus, 2)
                .isNotNull(Task::getDueDate)
                .between(Task::getDueDate, today, endDate)
                .orderByAsc(Task::getDueDate)
                .orderByAsc(Task::getId)
                .last("LIMIT 5");

        return taskMapper.selectList(query);
    }
}