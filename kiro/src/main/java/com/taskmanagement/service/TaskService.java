package com.taskmanagement.service;

import com.taskmanagement.exception.TaskNotFoundException;
import com.taskmanagement.model.Task;
import com.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for task business logic.
 * 
 * Validates Requirements:
 * - 1.1: Create tasks with non-completed status
 * - 2.1: Retrieve all tasks
 * - 3.1: Update task completion status
 * - 4.1: Delete tasks
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Creates a new task with the given description.
     *
     * @param description the task description
     * @return the created task
     */
    @Transactional
    public Task createTask(String description) {
        Task task = new Task();
        task.setDescription(description);
        task.setCompleted(false);
        return taskRepository.save(task);
    }

    /**
     * Retrieves all tasks.
     *
     * @return list of all tasks
     */
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    /**
     * Marks a task as completed.
     *
     * @param id the task ID
     * @return the updated task
     * @throws TaskNotFoundException if the task is not found
     */
    @Transactional
    public Task completeTask(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));
        task.setCompleted(true);
        return taskRepository.save(task);
    }

    /**
     * Deletes a task by ID.
     *
     * @param id the task ID
     * @throws TaskNotFoundException if the task is not found
     */
    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    /**
     * Finds a task by ID.
     *
     * @param id the task ID
     * @return optional containing the task if found
     */
    @Transactional(readOnly = true)
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }
}
