package com.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for creating a new task.
 * 
 * Validates Requirements:
 * - 1.5: Reject null descriptions
 * - 1.6: Reject empty descriptions
 */
public class CreateTaskRequest {
    
    @NotNull(message = "Description cannot be null")
    @NotBlank(message = "Description cannot be empty")
    private String description;
    
    public CreateTaskRequest() {
    }
    
    public CreateTaskRequest(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}
