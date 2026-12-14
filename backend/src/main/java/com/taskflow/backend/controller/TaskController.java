package com.taskflow.backend.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import com.taskflow.backend.constants.AuthConstants;
import com.taskflow.backend.constants.TaskConstants;
import com.taskflow.backend.dto.CreateTaskRequest;
import com.taskflow.backend.dto.MessageResponse;
import com.taskflow.backend.dto.TaskPageResponse;
import com.taskflow.backend.dto.TaskResponse;
import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.dto.UpdateTaskStatusRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.exception.BusinessException;
import com.taskflow.backend.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

        private final TaskService taskService;

        public TaskController(TaskService taskService) {

                this.taskService = taskService;
        }

        /**
         * 查询全部任务
         */
        @GetMapping
        public ResponseEntity<List<TaskResponse>> getTasks(
                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                List<TaskResponse> tasks = taskService.getTasksByUserId(userId)
                                .stream()
                                .map(TaskResponse::from)
                                .toList();

                return ResponseEntity.ok(tasks);
        }

        /**
         * 根据条件分页查询任务
         */
        @GetMapping("/page")
        public ResponseEntity<TaskPageResponse> getTaskPage(

                        @RequestParam(name = "page", defaultValue = "1") @Min(value = 1, message = "页码不能小于1") int page,

                        @RequestParam(name = "size", defaultValue = "10") @Min(value = 1, message = "每页数量应为1-100") @Max(value = TaskConstants.MAX_PAGE_SIZE, message = "每页数量应为1-100") int size,

                        @RequestParam(name = "keyword", required = false) @Size(max = 100, message = "搜索关键词不能超过100个字符") String keyword,

                        @RequestParam(name = "status", required = false) @Min(value = TaskConstants.STATUS_TODO, message = "任务状态无效") @Max(value = TaskConstants.STATUS_DONE, message = "任务状态无效") Integer status,

                        @RequestParam(name = "priority", required = false) @Min(value = TaskConstants.PRIORITY_HIGH, message = "任务优先级无效") @Max(value = TaskConstants.PRIORITY_LOW, message = "任务优先级无效") Integer priority,

                        @RequestParam(name = "category", required = false) @Size(max = 30, message = "分类不能超过30个字符") String category,

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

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
        public ResponseEntity<TaskResponse> getTaskDetail(

                        @PathVariable("id") Long taskId,

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                Task task = taskService.getTaskById(userId, taskId);

                if (task == null) {

                        throw new BusinessException(
                                        HttpStatus.NOT_FOUND,
                                        "任务不存在或无权限查看");
                }

                return ResponseEntity.ok(
                                TaskResponse.from(task));
        }

        /**
         * 创建任务
         */
        @PostMapping
        public ResponseEntity<TaskResponse> createTask(

                        @Valid @RequestBody CreateTaskRequest taskRequest,

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                Task task = taskService.createTask(
                                userId,
                                taskRequest);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(TaskResponse.from(task));
        }

        /**
         * 编辑任务
         */
        @PutMapping("/{id}")
        public ResponseEntity<MessageResponse> updateTask(

                        @PathVariable("id") Long taskId,

                        @Valid @RequestBody UpdateTaskRequest taskRequest,

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                if (!taskService.updateTask(
                                userId,
                                taskId,
                                taskRequest)) {

                        throw new BusinessException(
                                        HttpStatus.NOT_FOUND,
                                        "任务不存在或无权限修改");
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

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                if (!taskService.updateTaskStatus(
                                userId,
                                taskId,
                                taskRequest.status())) {

                        throw new BusinessException(
                                        HttpStatus.NOT_FOUND,
                                        "任务不存在或无权限修改");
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

                        @RequestAttribute(AuthConstants.USER_ID) Long userId) {

                if (!taskService.deleteTask(userId, taskId)) {

                        throw new BusinessException(
                                        HttpStatus.NOT_FOUND,
                                        "任务不存在或无权限删除");
                }

                return ResponseEntity.ok(
                                new MessageResponse("任务删除成功"));
        }
}