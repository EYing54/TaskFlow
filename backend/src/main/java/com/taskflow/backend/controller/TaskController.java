package com.taskflow.backend.controller;

import java.time.LocalDate;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.dto.UpdateTaskStatusRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
}, allowCredentials = "true")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 查询全部任务
     */
    @GetMapping
    public ResponseEntity<?> getTasks(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        return ResponseEntity.ok(
                taskService.getTasksByUserId(userId));
    }

    /**
     * 根据条件分页查询任务
     */
    @GetMapping("/page")
    public ResponseEntity<?> getTaskPage(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "priority", required = false) Integer priority,
            @RequestParam(name = "category", required = false) String category,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        if (page < 1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "页码不能小于1"));
        }

        if (size < 1 || size > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "每页数量应为1-100"));
        }

        if (keyword != null && keyword.trim().length() > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "搜索关键词不能超过100个字符"));
        }

        if (status != null && (status < 0 || status > 2)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "任务状态无效"));
        }

        if (priority != null && (priority < 1 || priority > 3)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "任务优先级无效"));
        }

        if (category != null && category.trim().length() > 30) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "分类不能超过30个字符"));
        }

        return ResponseEntity.ok(
                taskService.getTaskPage(
                        userId,
                        page,
                        size,
                        keyword,
                        status,
                        priority,
                        category));
    }

    /**
     * 查询任务详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskDetail(
            @PathVariable("id") Long taskId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        Task task = taskService.getTaskById(userId, taskId);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "任务不存在或无权限查看"));
        }

        return ResponseEntity.ok(task);
    }

    /**
     * 创建任务
     */
    @PostMapping
    public ResponseEntity<?> createTask(
            @RequestBody CreateTaskRequest taskRequest,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        String validationMessage = validateTaskFields(
                taskRequest.title(),
                taskRequest.description(),
                taskRequest.priority(),
                taskRequest.category());

        if (validationMessage != null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", validationMessage));
        }

        if (taskRequest.dueDate() != null
                && taskRequest.dueDate().isBefore(LocalDate.now())) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "截止日期不能早于今天"));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(userId, taskRequest));
    }

    /**
     * 编辑任务
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable("id") Long taskId,
            @RequestBody UpdateTaskRequest taskRequest,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        String validationMessage = validateTaskFields(
                taskRequest.title(),
                taskRequest.description(),
                taskRequest.priority(),
                taskRequest.category());

        if (validationMessage != null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", validationMessage));
        }

        boolean updated;

        try {
            updated = taskService.updateTask(userId, taskId, taskRequest);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", exception.getMessage()));
        }

        if (!updated) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "任务不存在或无权限修改"));
        }

        return ResponseEntity.ok(
                Map.of("message", "任务修改成功"));
    }

    /**
     * 修改任务状态
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTaskStatus(
            @PathVariable("id") Long taskId,
            @RequestBody UpdateTaskStatusRequest taskRequest,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        Integer status = taskRequest.status();

        if (status == null || status < 0 || status > 2) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "任务状态无效"));
        }

        if (!taskService.updateTaskStatus(userId, taskId, status)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "任务不存在或无权限修改"));
        }

        return ResponseEntity.ok(
                Map.of("message", "任务状态修改成功"));
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(
            @PathVariable("id") Long taskId,
            HttpServletRequest httpRequest) {

        HttpSession session = httpRequest.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Long userId)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "请先登录"));
        }

        if (!taskService.deleteTask(userId, taskId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "任务不存在或无权限删除"));
        }

        return ResponseEntity.ok(
                Map.of("message", "任务删除成功"));
    }

    /**
     * 校验任务基础字段
     */
    private String validateTaskFields(
            String title,
            String description,
            Integer priority,
            String category) {

        if (title == null || title.isBlank()) {
            return "任务标题不能为空";
        }

        if (title.trim().length() > 100) {
            return "任务标题不能超过100个字符";
        }

        if (description != null && description.length() > 2000) {
            return "任务描述不能超过2000个字符";
        }

        if (priority != null && (priority < 1 || priority > 3)) {
            return "任务优先级无效";
        }

        if (category != null && category.trim().length() > 30) {
            return "分类不能超过30个字符";
        }

        return null;
    }
}