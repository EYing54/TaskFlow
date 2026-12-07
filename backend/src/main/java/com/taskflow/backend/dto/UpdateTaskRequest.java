package com.taskflow.backend.dto;

import java.time.LocalDate;

public record UpdateTaskRequest(
        String title,
        String description,
        Integer priority,
        String category,
        LocalDate dueDate) {
}