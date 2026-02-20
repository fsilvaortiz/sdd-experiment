package com.taskmanagement.controller;

import com.taskmanagement.dto.CreateTaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.model.Task;
import com.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for task management operations.
 *
 * Validates Requirements:
 * - 1.1, 1.2, 1.3, 1.4: Create tasks
 * - 2.1, 2.2: List tasks
 * - 3.1, 3.2, 3.3: Complete tasks
 * - 4.1, 4.2, 4.3: Delete tasks
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Creates a new task.
     *
     * @param request the task creation request
     * @return the created task with HTTP 201
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@RequestBody @Valid CreateTaskRequest request) {
        Task task = taskService.createTask(request.getDescription());
        TaskResponse response = toTaskResponse(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all tasks.
     *
     * @return list of all tasks with HTTP 200
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        List<TaskResponse> responses = tasks.stream()
                .map(this::toTaskResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Retrieves a task by ID.
     *
     * @param id the task ID
     * @return the task with HTTP 200, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        Task task = taskService.findById(id)
                .orElseThrow(() -> new com.taskmanagement.exception.TaskNotFoundException(id));
        return ResponseEntity.ok(toTaskResponse(task));
    }

    /**
     * Marks a task as completed.
     *
     * @param id the task ID
     * @return the updated task with HTTP 200
     * @throws com.taskmanagement.exception.TaskNotFoundException if task not found (returns 404)
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<TaskResponse> completeTask(@PathVariable Long id) {
        Task task = taskService.completeTask(id);
        TaskResponse response = toTaskResponse(task);
        return ResponseEntity.ok(response);
    }

    /**
     * Converts a Task entity to TaskResponse DTO.
     */
    private TaskResponse toTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }

    /**
     * Deletes a task by ID.
     *
     * @param id the task ID
     * @return HTTP 204 on success
     * @throws com.taskmanagement.exception.TaskNotFoundException if task not found (returns 404)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
