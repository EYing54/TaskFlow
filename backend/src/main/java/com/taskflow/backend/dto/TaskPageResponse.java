package com.taskflow.backend.dto;

import java.util.List;
import java.util.Map;

public record TaskPageResponse(

                List<TaskResponse> records,

                long total,
                long page,
                long size,
                long pages,

                Map<String, Long> counts) {
}