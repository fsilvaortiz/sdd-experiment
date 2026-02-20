package com.taskmanagement.exception;

/**
 * Exception thrown when a task fails business validation rules.
 * 
 * This exception is used for domain-level validation errors, such as invalid task states,
 * business rule violations, or other conditions that prevent a task operation from completing.
 * 
 * Validates Requirements:
 * - 5.1: Provide descriptive error messages for validation failures
 */
public class InvalidTaskException extends TaskException {
    
    /**
     * Constructs a new InvalidTaskException with the specified detail message.
     * 
     * @param message the detail message explaining the validation failure
     */
    public InvalidTaskException(String message) {
        super(message);
    }
}
