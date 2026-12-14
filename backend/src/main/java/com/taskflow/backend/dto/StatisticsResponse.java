package com.taskflow.backend.dto;

import java.util.List;

public record StatisticsResponse(

                long total,
                long todo,
                long inProgress,
                long done,
                double rate,

                List<PriorityCount> priorityDist,
                List<CategoryCount> categoryDist,
                List<TaskResponse> dueSoon) {

        /**
         * 优先级统计数据
         */
        public record PriorityCount(
                        int priority,
                        long cnt) {
        }

        /**
         * 分类统计数据
         */
        public record CategoryCount(
                        String category,
                        long cnt) {
        }
}