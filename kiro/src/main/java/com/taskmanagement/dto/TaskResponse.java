package com.taskmanagement.dto;

import java.time.LocalDateTime;

/**
 * DTO for task responses.
 * 
 * Validates Requirements:
 * - 2.2: Include all required fields in responses
 */
public class TaskResponse {
    
    private Long id;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    
    public TaskResponse() {
    }
    
    public TaskResponse(Long id, String description, boolean completed, LocalDateTime createdAt) {
        this.id = id;
        this.description = description;
        this.completed = completed;
        this.createdAt = createdAt;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
