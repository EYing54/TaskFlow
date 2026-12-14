package com.taskflow.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
                @NotNull(message = "任务状态无效") @Min(value = 0, message = "任务状态无效") @Max(value = 2, message = "任务状态无效") Integer status) {
}