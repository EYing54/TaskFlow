package com.taskflow.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.MessageResponse;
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
        public ResponseEntity<?> getTasks(
                        @RequestAttribute("userId") Long userId) {

                return ResponseEntity.ok(
                                taskService.getTasksByUserId(userId));
        }

        /**
         * 根据条件分页查询任务
         */
        @GetMapping("/page")
        public ResponseEntity<?> getTaskPage(

                        @RequestParam(name = "page", defaultValue = "1") @Min(value = 1, message = "页码不能小于1") int page,

                        @RequestParam(name = "size", defaultValue = "10") @Min(value = 1, message = "每页数量应为1-100") @Max(value = 100, message = "每页数量应为1-100") int size,

                        @RequestParam(name = "keyword", required = false) @Size(max = 100, message = "搜索关键词不能超过100个字符") String keyword,

                        @RequestParam(name = "status", required = false) @Min(value = 0, message = "任务状态无效") @Max(value = 2, message = "任务状态无效") Integer status,

                        @RequestParam(name = "priority", required = false) @Min(value = 1, message = "任务优先级无效") @Max(value = 3, message = "任务优先级无效") Integer priority,

                        @RequestParam(name = "category", required = false) @Size(max = 30, message = "分类不能超过30个字符") String category,

                        @RequestAttribute("userId") Long userId) {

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
                        @RequestAttribute("userId") Long userId) {

                Task task = taskService.getTaskById(userId, taskId);

                if (task == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                        .body(new MessageResponse(
                                                        "任务不存在或无权限查看"));
                }

                return ResponseEntity.ok(task);
        }

        /**
         * 创建任务
         */
        @PostMapping
        public ResponseEntity<Task> createTask(
                        @Valid @RequestBody CreateTaskRequest taskRequest,
                        @RequestAttribute("userId") Long userId) {

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(taskService.createTask(userId, taskRequest));
        }

        /**
         * 编辑任务
         */
        @PutMapping("/{id}")
        public ResponseEntity<MessageResponse> updateTask(
                        @PathVariable("id") Long taskId,
                        @Valid @RequestBody UpdateTaskRequest taskRequest,
                        @RequestAttribute("userId") Long userId) {

                boolean updated;

                try {
                        updated = taskService.updateTask(
                                        userId,
                                        taskId,
                                        taskRequest);
                } catch (IllegalArgumentException exception) {
                        return ResponseEntity.badRequest()
                                        .body(new MessageResponse(
                                                        exception.getMessage()));
                }

                if (!updated) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                        .body(new MessageResponse(
                                                        "任务不存在或无权限修改"));
                }

                return ResponseEntity.ok(
                                new MessageResponse("任务修改成功"));
        }

        /**
         * 修改任务状态
         */
        @PatchMapping("/{id}/status")
        public ResponseEntity<MessageResponse> updateTaskStatus(
                        @PathVariable("id") Long taskId,
                        @Valid @RequestBody UpdateTaskStatusRequest taskRequest,
                        @RequestAttribute("userId") Long userId) {

                if (!taskService.updateTaskStatus(
                                userId,
                                taskId,
                                taskRequest.status())) {

                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                        .body(new MessageResponse(
                                                        "任务不存在或无权限修改"));
                }

                return ResponseEntity.ok(
                                new MessageResponse("任务状态修改成功"));
        }

        /**
         * 删除任务
         */
        @DeleteMapping("/{id}")
        public ResponseEntity<MessageResponse> deleteTask(
                        @PathVariable("id") Long taskId,
                        @RequestAttribute("userId") Long userId) {

                if (!taskService.deleteTask(userId, taskId)) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                        .body(new MessageResponse(
                                                        "任务不存在或无权限删除"));
                }

                return ResponseEntity.ok(
                                new MessageResponse("任务删除成功"));
        }
}