package com.taskflow.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(

                @NotBlank(message = "任务标题不能为空") @Size(max = 100, message = "任务标题不能超过100个字符") String title,

                @Size(max = 2000, message = "任务描述不能超过2000个字符") String description,

                @Min(value = 1, message = "任务优先级无效") @Max(value = 3, message = "任务优先级无效") Integer priority,

                @Size(max = 30, message = "分类不能超过30个字符") String category,

                LocalDate dueDate) {

        public UpdateTaskRequest {
                title = title == null ? null : title.trim();
                category = category == null ? null : category.trim();
        }
}