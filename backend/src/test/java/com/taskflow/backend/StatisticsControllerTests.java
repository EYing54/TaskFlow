package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
class StatisticsControllerTests {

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
     * 创建具有指定属性的测试任务
     */
    private Task createTestTask(
            User user,
            String title,
            int priority,
            int status,
            String category,
            LocalDate dueDate) {

        CreateTaskRequest request = new CreateTaskRequest(
                title,
                "统计功能测试任务",
                priority,
                category,
                dueDate);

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
     * 没有任务时返回空统计结果
     */
    @Test
    void overviewShouldReturnEmptyStatistics() throws Exception {

        User user = createTestUser();

        mockMvc.perform(get("/api/stats/overview")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.todo").value(0))
                .andExpect(jsonPath("$.inProgress").value(0))
                .andExpect(jsonPath("$.done").value(0))
                .andExpect(jsonPath("$.rate").value(0.0))
                .andExpect(jsonPath("$.priorityDist.length()").value(3))
                .andExpect(jsonPath("$.priorityDist[0].cnt").value(0))
                .andExpect(jsonPath("$.priorityDist[1].cnt").value(0))
                .andExpect(jsonPath("$.priorityDist[2].cnt").value(0))
                .andExpect(jsonPath("$.categoryDist").isEmpty())
                .andExpect(jsonPath("$.dueSoon").isEmpty());
    }

    /**
     * 正确统计任务状态、完成率、优先级与分类
     */
    @Test
    void overviewShouldReturnCorrectStatistics() throws Exception {

        User user = createTestUser();

        createTestTask(
                user, "任务1", 1, 0, "学习", null);

        createTestTask(
                user, "任务2", 2, 1, "学习", null);

        createTestTask(
                user, "任务3", 2, 2, "学习", null);

        createTestTask(
                user, "任务4", 3, 2, "生活", null);

        mockMvc.perform(get("/api/stats/overview")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.todo").value(1))
                .andExpect(jsonPath("$.inProgress").value(1))
                .andExpect(jsonPath("$.done").value(2))
                .andExpect(jsonPath("$.rate").value(50.0))

                // 优先级统计
                .andExpect(jsonPath("$.priorityDist.length()").value(3))
                .andExpect(jsonPath("$.priorityDist[0].priority").value(1))
                .andExpect(jsonPath("$.priorityDist[0].cnt").value(1))
                .andExpect(jsonPath("$.priorityDist[1].priority").value(2))
                .andExpect(jsonPath("$.priorityDist[1].cnt").value(2))
                .andExpect(jsonPath("$.priorityDist[2].priority").value(3))
                .andExpect(jsonPath("$.priorityDist[2].cnt").value(1))

                // 分类统计
                .andExpect(jsonPath("$.categoryDist.length()").value(2))
                .andExpect(jsonPath("$.categoryDist[0].category").value("学习"))
                .andExpect(jsonPath("$.categoryDist[0].cnt").value(3))
                .andExpect(jsonPath("$.categoryDist[1].category").value("生活"))
                .andExpect(jsonPath("$.categoryDist[1].cnt").value(1));
    }

    /**
     * 只统计当前用户的任务
     */
    @Test
    void overviewShouldOnlyIncludeCurrentUsersTasks()
            throws Exception {

        User user = createTestUser();
        User otherUser = createTestUser();

        createTestTask(
                user,
                "自己的任务",
                1,
                0,
                "学习",
                LocalDate.now().plusDays(1));

        createTestTask(
                otherUser,
                "其他用户任务",
                2,
                2,
                "生活",
                LocalDate.now().plusDays(2));

        createTestTask(
                otherUser,
                "其他用户临期任务",
                3,
                0,
                "工作",
                LocalDate.now());

        mockMvc.perform(get("/api/stats/overview")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.todo").value(1))
                .andExpect(jsonPath("$.done").value(0))
                .andExpect(jsonPath("$.rate").value(0.0))
                .andExpect(jsonPath("$.priorityDist[0].cnt").value(1))
                .andExpect(jsonPath("$.priorityDist[1].cnt").value(0))
                .andExpect(jsonPath("$.priorityDist[2].cnt").value(0))
                .andExpect(jsonPath("$.categoryDist.length()").value(1))
                .andExpect(jsonPath("$.dueSoon.length()").value(1))
                .andExpect(jsonPath("$.dueSoon[0].title")
                        .value("自己的任务"));
    }

    /**
     * 只返回指定日期范围内的未完成任务
     */
    @Test
    void overviewShouldFilterDueSoonTasks() throws Exception {

        User user = createTestUser();

        LocalDate today = LocalDate.now();

        createTestTask(
                user, "今天到期", 1, 0,
                "学习", today);

        createTestTask(
                user, "三天后到期", 2, 1,
                "学习", today.plusDays(3));

        createTestTask(
                user, "七天后到期", 2, 0,
                "学习", today.plusDays(7));

        createTestTask(
                user, "八天后到期", 2, 0,
                "学习", today.plusDays(8));

        createTestTask(
                user, "已经逾期", 1, 0,
                "学习", today.minusDays(1));

        createTestTask(
                user, "已完成任务", 2, 2,
                "学习", today.plusDays(2));

        createTestTask(
                user, "无截止日期", 3, 0,
                "学习", null);

        mockMvc.perform(get("/api/stats/overview")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(7))
                .andExpect(jsonPath("$.dueSoon.length()").value(3))
                .andExpect(jsonPath("$.dueSoon[0].title")
                        .value("今天到期"))
                .andExpect(jsonPath("$.dueSoon[1].title")
                        .value("三天后到期"))
                .andExpect(jsonPath("$.dueSoon[2].title")
                        .value("七天后到期"));
    }

    /**
     * 临期任务最多返回5条，并按照截止日期排序
     */
    @Test
    void overviewShouldLimitDueSoonTasks() throws Exception {

        User user = createTestUser();

        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 1; i--) {

            createTestTask(
                    user,
                    "临期任务" + i,
                    2,
                    0,
                    "学习",
                    today.plusDays(i));
        }

        mockMvc.perform(get("/api/stats/overview")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.dueSoon.length()").value(5))
                .andExpect(jsonPath("$.dueSoon[0].title")
                        .value("临期任务1"))
                .andExpect(jsonPath("$.dueSoon[4].title")
                        .value("临期任务5"));
    }

    /**
     * 未登录用户不能访问统计接口
     */
    @Test
    void overviewShouldRejectUnauthenticatedUser()
            throws Exception {

        mockMvc.perform(get("/api/stats/overview"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("请先登录"));
    }
}