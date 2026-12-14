package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.service.TaskService;
import com.taskflow.backend.service.UserService;

@SpringBootTest
@Transactional
class TaskQueryTests {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .defaultRequest(get("/")
                        .header("X-TaskFlow-Request", "1"))
                .build();
    }

    /**
     * 创建测试用户
     */
    private User createTestUser() {
        String username = "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        assertTrue(userService.register(
                username,
                "123456",
                "测试用户"));

        User user = userService.findByUsername(username);

        assertNotNull(user);

        return user;
    }

    /**
     * 创建测试Session
     */
    private MockHttpSession createSession(User user) {
        MockHttpSession session = new MockHttpSession();

        session.setAttribute("userId", user.getId());

        return session;
    }

    /**
     * 创建指定属性的测试任务
     */
    private Task createTestTask(
            User user,
            String title,
            String description,
            Integer priority,
            Integer status,
            String category) {

        CreateTaskRequest request = new CreateTaskRequest(
                title,
                description,
                priority,
                category,
                null);

        Task task = taskService.createTask(
                user.getId(),
                request);

        assertNotNull(task.getId());

        if (status != 0) {
            assertTrue(taskService.updateTaskStatus(
                    user.getId(),
                    task.getId(),
                    status));
        }

        return task;
    }

    /**
     * 测试默认分页参数
     */
    @Test
    void queryShouldUseDefaultPagination() throws Exception {
        User user = createTestUser();

        for (int i = 1; i <= 12; i++) {
            createTestTask(
                    user,
                    "测试任务" + i,
                    "测试描述",
                    2,
                    0,
                    "学习");
        }

        mockMvc.perform(get("/api/tasks/page")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.total").value(12))
                .andExpect(jsonPath("$.pages").value(2))
                .andExpect(jsonPath("$.records.length()").value(10));
    }

    /**
     * 测试第二页数据和排序
     */
    @Test
    void queryShouldReturnRequestedPage() throws Exception {
        User user = createTestUser();

        Task oldest = createTestTask(
                user, "任务1", "", 2, 0, "学习");

        createTestTask(
                user, "任务2", "", 2, 0, "学习");

        createTestTask(
                user, "任务3", "", 2, 0, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("page", "2")
                .param("size", "2")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.pages").value(2))
                .andExpect(jsonPath("$.records.length()").value(1))
                .andExpect(jsonPath("$.records[0].id")
                        .value(oldest.getId()));
    }

    /**
     * 测试关键词搜索标题和描述
     */
    @Test
    void queryShouldSearchTitleAndDescription() throws Exception {
        User user = createTestUser();

        createTestTask(
                user, "Java学习", "复习课程",
                2, 0, "学习");

        createTestTask(
                user, "技术复习", "Java语法练习",
                2, 0, "学习");

        createTestTask(
                user, "购买物品", "购买日常用品",
                2, 0, "生活");

        mockMvc.perform(get("/api/tasks/page")
                .param("keyword", "Java")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.records.length()").value(2));
    }

    /**
     * 测试多个条件组合查询
     */
    @Test
    void queryShouldCombineFilters() throws Exception {
        User user = createTestUser();

        Task expected = createTestTask(
                user, "Java学习", "目标任务",
                1, 0, "学习");

        createTestTask(
                user, "Java复习", "优先级不同",
                2, 0, "学习");

        createTestTask(
                user, "Java练习", "状态不同",
                1, 2, "学习");

        createTestTask(
                user, "Java项目", "分类不同",
                1, 0, "工作");

        createTestTask(
                user, "Python学习", "关键词不同",
                1, 0, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("keyword", "Java")
                .param("status", "0")
                .param("priority", "1")
                .param("category", "学习")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].id")
                        .value(expected.getId()));
    }

    /**
     * 测试用户数据隔离
     */
    @Test
    void queryShouldOnlyReturnCurrentUsersTasks() throws Exception {
        User user = createTestUser();
        User otherUser = createTestUser();

        Task ownTask = createTestTask(
                user, "Java学习", "自己的任务",
                2, 0, "学习");

        createTestTask(
                otherUser, "其他任务", "Java学习",
                2, 0, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("keyword", "Java")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records.length()").value(1))
                .andExpect(jsonPath("$.records[0].id")
                        .value(ownTask.getId()))
                .andExpect(jsonPath("$.counts.all").value(1));
    }

    /**
     * 测试状态统计不受分页及筛选影响
     */
    @Test
    void queryShouldPreserveGlobalTaskCounts() throws Exception {
        User user = createTestUser();

        createTestTask(
                user, "待办任务1", "", 2, 0, "学习");

        createTestTask(
                user, "待办任务2", "", 2, 0, "学习");

        createTestTask(
                user, "进行中任务", "", 2, 1, "学习");

        createTestTask(
                user, "已完成任务", "", 2, 2, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("status", "0")
                .param("size", "1")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.records.length()").value(1))
                .andExpect(jsonPath("$.counts.all").value(4))
                .andExpect(jsonPath("$.counts['0']").value(2))
                .andExpect(jsonPath("$.counts['1']").value(1))
                .andExpect(jsonPath("$.counts['2']").value(1));
    }

    /**
     * 测试无匹配结果
     */
    @Test
    void queryShouldReturnEmptyPageWhenNoMatch() throws Exception {
        User user = createTestUser();

        createTestTask(
                user, "Java学习", "", 2, 0, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("keyword", "不存在的关键词")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.records").isArray())
                .andExpect(jsonPath("$.records").isEmpty())
                .andExpect(jsonPath("$.counts.all").value(1));
    }

    /**
     * 测试页码超出范围
     */
    @Test
    void queryShouldReturnEmptyRecordsWhenPageExceedsLimit()
            throws Exception {

        User user = createTestUser();

        createTestTask(
                user, "测试任务", "", 2, 0, "学习");

        mockMvc.perform(get("/api/tasks/page")
                .param("page", "5")
                .param("size", "10")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.pages").value(1))
                .andExpect(jsonPath("$.records").isEmpty());
    }

    /**
     * 测试非法页码
     */
    @Test
    void queryShouldRejectInvalidPage() throws Exception {
        User user = createTestUser();

        mockMvc.perform(get("/api/tasks/page")
                .param("page", "0")
                .session(createSession(user)))
                .andExpect(status().isBadRequest());
    }

    /**
     * 测试非法分页数量
     */
    @Test
    void queryShouldRejectInvalidPageSize() throws Exception {
        User user = createTestUser();

        mockMvc.perform(get("/api/tasks/page")
                .param("size", "101")
                .session(createSession(user)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/tasks/page")
                .param("size", "0")
                .session(createSession(user)))
                .andExpect(status().isBadRequest());
    }

    /**
     * 测试非法筛选参数
     */
    @Test
    void queryShouldRejectInvalidFilters() throws Exception {
        User user = createTestUser();

        mockMvc.perform(get("/api/tasks/page")
                .param("status", "3")
                .session(createSession(user)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/tasks/page")
                .param("priority", "4")
                .session(createSession(user)))
                .andExpect(status().isBadRequest());
    }

    /**
     * 测试未登录用户不能查询任务
     */
    @Test
    void queryShouldRejectUnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/tasks/page"))
                .andExpect(status().isUnauthorized());
    }
}