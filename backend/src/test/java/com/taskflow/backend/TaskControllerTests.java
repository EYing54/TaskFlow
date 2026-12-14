package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class TaskControllerTests {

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
     * 创建已认证的测试Session
     */
    private MockHttpSession createSession(User user) {
        MockHttpSession session = new MockHttpSession();

        session.setAttribute("userId", user.getId());

        return session;
    }

    /**
     * 为指定用户创建测试任务
     */
    private Task createTestTask(User user) {
        CreateTaskRequest request = new CreateTaskRequest(
                "测试任务",
                "用于验证任务管理功能",
                2,
                "学习",
                null);

        Task task = taskService.createTask(
                user.getId(),
                request);

        assertNotNull(task.getId());

        return task;
    }

    /**
     * 用户可以查看自己的任务详情
     */
    @Test
    void getTaskDetailShouldAllowOwner() throws Exception {
        User user = createTestUser();
        Task task = createTestTask(user);

        mockMvc.perform(get("/api/tasks/{id}", task.getId())
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value("测试任务"))
                .andExpect(jsonPath("$.description")
                        .value("用于验证任务管理功能"))
                .andExpect(jsonPath("$.priority").value(2))
                .andExpect(jsonPath("$.status").value(0))
                .andExpect(jsonPath("$.category").value("学习"))
                .andExpect(jsonPath("$.source").value(1))
                .andExpect(jsonPath("$.createTime").exists())
                .andExpect(jsonPath("$.updateTime").exists());
    }

    /**
     * 用户不能查看其他用户的任务详情
     */
    @Test
    void getTaskDetailShouldRejectOtherUser() throws Exception {
        User owner = createTestUser();
        User otherUser = createTestUser();
        Task task = createTestTask(owner);

        mockMvc.perform(get("/api/tasks/{id}", task.getId())
                .session(createSession(otherUser)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("任务不存在或无权限查看"))
                .andExpect(jsonPath("$.title").doesNotExist());
    }

    /**
     * 未登录用户不能查看任务详情
     */
    @Test
    void getTaskDetailShouldRejectUnauthenticatedUser()
            throws Exception {

        User user = createTestUser();
        Task task = createTestTask(user);

        mockMvc.perform(get("/api/tasks/{id}", task.getId()))
                .andExpect(status().isUnauthorized());
    }

    /**
     * 查询已删除的任务应返回404
     */
    @Test
    void getTaskDetailShouldRejectMissingTask() throws Exception {
        User user = createTestUser();
        Task task = createTestTask(user);

        assertTrue(taskService.deleteTask(
                user.getId(),
                task.getId()));

        mockMvc.perform(get("/api/tasks/{id}", task.getId())
                .session(createSession(user)))
                .andExpect(status().isNotFound());
    }

    /**
     * 用户可以删除自己的任务
     */
    @Test
    void deleteTaskShouldAllowOwner() throws Exception {
        User user = createTestUser();
        Task task = createTestTask(user);

        MockHttpSession session = createSession(user);

        mockMvc.perform(delete("/api/tasks/{id}", task.getId())
                .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("任务删除成功"));

        mockMvc.perform(get("/api/tasks")
                .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    /**
     * 用户不能删除其他用户的任务
     */
    @Test
    void deleteTaskShouldRejectOtherUser() throws Exception {
        User owner = createTestUser();
        User otherUser = createTestUser();
        Task task = createTestTask(owner);

        mockMvc.perform(delete("/api/tasks/{id}", task.getId())
                .session(createSession(otherUser)))
                .andExpect(status().isNotFound());

        assertTrue(taskService.getTasksByUserId(owner.getId())
                .stream()
                .anyMatch(item -> task.getId().equals(item.getId())));
    }

    /**
     * 未登录用户不能删除任务
     */
    @Test
    void deleteTaskShouldRejectUnauthenticatedUser()
            throws Exception {

        User user = createTestUser();
        Task task = createTestTask(user);

        mockMvc.perform(delete("/api/tasks/{id}", task.getId()))
                .andExpect(status().isUnauthorized());

        assertTrue(taskService.getTasksByUserId(user.getId())
                .stream()
                .anyMatch(item -> task.getId().equals(item.getId())));
    }

    /**
     * 重复删除已不存在的任务应返回404
     */
    @Test
    void deleteTaskShouldRejectMissingTask() throws Exception {
        User user = createTestUser();
        Task task = createTestTask(user);

        MockHttpSession session = createSession(user);

        mockMvc.perform(delete("/api/tasks/{id}", task.getId())
                .session(session))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/tasks/{id}", task.getId())
                .session(session))
                .andExpect(status().isNotFound());
    }

    /**
     * 删除一个任务不会影响同一用户的其他任务
     */
    @Test
    void deleteTaskShouldPreserveOtherTasks() throws Exception {
        User user = createTestUser();
        Task target = createTestTask(user);
        Task remaining = createTestTask(user);

        mockMvc.perform(delete("/api/tasks/{id}", target.getId())
                .session(createSession(user)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tasks")
                .session(createSession(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        assertTrue(taskService.getTasksByUserId(user.getId())
                .stream()
                .anyMatch(item -> remaining.getId().equals(item.getId())));
    }
}