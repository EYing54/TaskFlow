package com.taskflow.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import com.taskflow.backend.constants.TaskConstants;

public record UpdateTaskStatusRequest(
                @NotNull(message = "任务状态无效") @Min(value = TaskConstants.STATUS_TODO, message = "任务状态无效") @Max(value = TaskConstants.STATUS_DONE, message = "任务状态无效") Integer status) {
}