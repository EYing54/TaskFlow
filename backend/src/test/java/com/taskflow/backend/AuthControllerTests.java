package com.taskflow.backend;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.taskflow.backend.entity.User;
import com.taskflow.backend.service.UserService;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class AuthControllerTests {

    private static final String TEST_PASSWORD = "123456";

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
     * 生成独立的测试用户名，避免与已有用户冲突
     */
    private String generateUsername() {
        return "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }

    /**
     * 构造注册请求
     */
    private String registerJson(String username, String password) {
        return """
                {
                    "username": "%s",
                    "password": "%s",
                    "nickname": "测试用户"
                }
                """.formatted(username, password);
    }

    /**
     * 构造登录请求
     */
    private String loginJson(String username, String password) {
        return """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(username, password);
    }

    /**
     * 创建用于测试的用户
     */
    private String createTestUser() throws Exception {
        String username = generateUsername();

        mockMvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson(username, TEST_PASSWORD)))
                .andExpect(status().isCreated());

        return username;
    }

    /**
     * 登录并获取Session
     */
    private MockHttpSession loginTestUser(String username)
            throws Exception {

        MockHttpSession session = (MockHttpSession) mockMvc
                .perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(username, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);

        assertNotNull(session);

        return session;
    }

    /**
     * 测试正常注册
     */
    @Test
    void registerShouldCreateUser() throws Exception {
        String username = createTestUser();

        User user = userService.findByUsername(username);

        assertNotNull(user);
    }

    /**
     * 测试密码以BCrypt密文存储
     */
    @Test
    void registerShouldEncryptPassword() throws Exception {
        String username = createTestUser();

        User user = userService.findByUsername(username);

        assertNotNull(user);
        assertNotEquals(TEST_PASSWORD, user.getPassword());

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        assertTrue(
                encoder.matches(TEST_PASSWORD, user.getPassword()));
    }

    /**
     * 测试拒绝重复用户名注册
     */
    @Test
    void registerShouldRejectDuplicateUsername() throws Exception {
        String username = createTestUser();

        mockMvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson(username, TEST_PASSWORD)))
                .andExpect(status().isConflict());
    }

    /**
     * 测试拒绝长度不足的密码
     */
    @Test
    void registerShouldRejectShortPassword() throws Exception {
        mockMvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson(generateUsername(), "12345")))
                .andExpect(status().isBadRequest());
    }

    /**
     * 测试正确密码登录并获取当前用户
     */
    @Test
    void loginShouldCreateAuthenticatedSession() throws Exception {
        String username = createTestUser();

        MockHttpSession session = loginTestUser(username);

        mockMvc.perform(get("/auth/me")
                .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    /**
     * 测试错误密码登录
     */
    @Test
    void loginShouldRejectIncorrectPassword() throws Exception {
        String username = createTestUser();

        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(username, "wrongPassword")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("用户名或密码错误"));
    }

    /**
     * 测试不存在的用户登录
     */
    @Test
    void loginShouldRejectUnknownUsername() throws Exception {
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(generateUsername(), TEST_PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("用户名或密码错误"));
    }

    /**
     * 测试未登录访问任务接口
     */
    @Test
    void tasksShouldRejectUnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * 测试已登录用户能够访问任务接口
     */
    @Test
    void tasksShouldAllowAuthenticatedUser() throws Exception {
        String username = createTestUser();

        MockHttpSession session = loginTestUser(username);

        mockMvc.perform(get("/api/tasks")
                .session(session))
                .andExpect(status().isOk());
    }

    /**
     * 测试退出登录后Session失效
     */
    @Test
    void logoutShouldInvalidateSession() throws Exception {
        String username = createTestUser();

        MockHttpSession session = loginTestUser(username);

        mockMvc.perform(post("/logout")
                .session(session))
                .andExpect(status().isOk());

        assertTrue(session.isInvalid());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }
}