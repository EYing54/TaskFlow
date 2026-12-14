package com.taskflow.backend;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.taskflow.backend.dto.UpdateTaskRequest;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.mapper.TaskMapper;
import com.taskflow.backend.service.TaskService;
import com.taskflow.backend.exception.BusinessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class TaskflowBackendApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private TaskMapper taskMapper;

	@Autowired
	private TaskService taskService;

	@Test
	void contextLoads() {
	}

	@Test
	void databaseConnectionTest() {
		Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		assertEquals(1, result);
	}

	/**
	 * 创建测试任务
	 */
	private Task createTestTask(LocalDate dueDate) {
		Task task = new Task();

		task.setUserId(1L);
		task.setTitle("测试任务");
		task.setDescription("用于任务编辑测试");
		task.setPriority(2);
		task.setStatus(2);
		task.setCategory("测试");
		task.setDueDate(dueDate);
		task.setSource(1);

		taskMapper.insert(task);

		return task;
	}

	/**
	 * 测试编辑任务不会修改所属用户和任务状态
	 */
	@Test
	void updateTaskShouldPreserveStatusAndOwner() {
		Task task = createTestTask(LocalDate.now().plusDays(1));

		UpdateTaskRequest request = new UpdateTaskRequest(
				"修改后的标题",
				"修改后的描述",
				1,
				"测试分类",
				task.getDueDate());

		assertTrue(taskService.updateTask(1L, task.getId(), request));

		Task updatedTask = taskMapper.selectById(task.getId());

		assertEquals(Long.valueOf(1L), updatedTask.getUserId());
		assertEquals(Integer.valueOf(2), updatedTask.getStatus());
		assertEquals("修改后的标题", updatedTask.getTitle());
	}

	/**
	 * 测试允许保留原来的逾期日期
	 */
	@Test
	void updateTaskShouldAllowKeepingExistingOverdueDate() {
		LocalDate overdueDate = LocalDate.now().minusDays(1);

		Task task = createTestTask(overdueDate);

		UpdateTaskRequest request = new UpdateTaskRequest(
				"修改后的标题",
				task.getDescription(),
				task.getPriority(),
				task.getCategory(),
				overdueDate);

		assertTrue(taskService.updateTask(1L, task.getId(), request));

		Task updatedTask = taskMapper.selectById(task.getId());

		assertEquals(overdueDate, updatedTask.getDueDate());
	}

	/**
	 * 测试拒绝设置新的过去日期
	 */
	@Test
	void updateTaskShouldRejectNewOverdueDate() {
		Task task = createTestTask(LocalDate.now().plusDays(1));

		LocalDate overdueDate = LocalDate.now().minusDays(1);

		UpdateTaskRequest request = new UpdateTaskRequest(
				"修改后的标题",
				task.getDescription(),
				task.getPriority(),
				task.getCategory(),
				overdueDate);

		BusinessException exception = assertThrows(
				BusinessException.class,
				() -> taskService.updateTask(
						1L,
						task.getId(),
						request));

		assertEquals(
				"截止日期不能早于今天",
				exception.getMessage());
	}

	/**
	 * 测试允许清空截止日期
	 */
	@Test
	void updateTaskShouldAllowClearingDueDate() {
		Task task = createTestTask(LocalDate.now().minusDays(1));

		UpdateTaskRequest request = new UpdateTaskRequest(
				"修改后的标题",
				task.getDescription(),
				task.getPriority(),
				task.getCategory(),
				null);

		assertTrue(taskService.updateTask(1L, task.getId(), request));

		Task updatedTask = taskMapper.selectById(task.getId());

		assertNull(updatedTask.getDueDate());
	}

	/**
	 * 测试不能修改其他用户的任务
	 */
	@Test
	void updateTaskShouldRejectOtherUsersTask() {
		Task task = createTestTask(LocalDate.now().plusDays(1));

		UpdateTaskRequest request = new UpdateTaskRequest(
				"修改后的标题",
				task.getDescription(),
				task.getPriority(),
				task.getCategory(),
				task.getDueDate());

		assertFalse(taskService.updateTask(999L, task.getId(), request));
	}
}