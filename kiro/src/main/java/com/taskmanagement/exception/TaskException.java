package com.taskmanagement.exception;

/**
 * Base exception for all task-related domain exceptions.
 * 
 * This serves as the parent class for all custom exceptions in the task management domain,
 * providing a common type for exception handling and a consistent error messaging approach.
 * 
 * Validates Requirements:
 * - 5.1: Provide descriptive error messages for all error conditions
 */
public class TaskException extends RuntimeException {
    
    /**
     * Constructs a new TaskException with the specified detail message.
     * 
     * @param message the detail message explaining the exception
     */
    public TaskException(String message) {
        super(message);
    }
}
