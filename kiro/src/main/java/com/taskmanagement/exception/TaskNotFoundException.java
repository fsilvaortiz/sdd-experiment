package com.taskmanagement.exception;

/**
 * Exception thrown when a task is not found by its ID.
 * 
 * Validates Requirements:
 * - 3.3: Handle non-existent task IDs in complete operations
 * - 4.3: Handle non-existent task IDs in delete operations
 */
public class TaskNotFoundException extends TaskException {
    
    /**
     * Constructs a new TaskNotFoundException with a message indicating the task ID.
     * 
     * @param id the ID of the task that was not found
     */
    public TaskNotFoundException(Long id) {
        super("Task not found with id: " + id);
    }
}
