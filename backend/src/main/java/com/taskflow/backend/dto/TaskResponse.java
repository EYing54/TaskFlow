package com.taskflow.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.taskflow.backend.entity.Task;

public record TaskResponse(

        Long id,
        String title,
        String description,
        Integer priority,
        Integer status,
        String category,
        LocalDate dueDate,
        Integer source,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    /**
     * 将任务实体转换为响应对象
     */
    public static TaskResponse from(Task task) {

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getCategory(),
                task.getDueDate(),
                task.getSource(),
                task.getCreateTime(),
                task.getUpdateTime());
    }
}