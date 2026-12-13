package com.taskflow.backend.dto;

import java.util.List;
import java.util.Map;

import com.taskflow.backend.entity.Task;

public record TaskPageResponse(
        List<Task> records,
        long total,
        long page,
        long size,
        long pages,
        Map<String, Long> counts) {
}