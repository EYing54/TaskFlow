package com.taskflow.backend.constants;

public final class TaskConstants {

    // 任务状态
    public static final int STATUS_TODO = 0;
    public static final int STATUS_IN_PROGRESS = 1;
    public static final int STATUS_DONE = 2;

    // 任务优先级
    public static final int PRIORITY_HIGH = 1;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_LOW = 3;

    // 任务来源
    public static final int SOURCE_MANUAL = 1;

    // 默认任务属性
    public static final String DEFAULT_CATEGORY = "学习";

    // 分页配置
    public static final int MAX_PAGE_SIZE = 100;

    // 任务数量统计
    public static final String COUNT_ALL = "all";

    // 临期任务统计配置
    public static final int DUE_SOON_DAYS = 7;
    public static final int DUE_SOON_LIMIT = 5;

    private TaskConstants() {
    }
}