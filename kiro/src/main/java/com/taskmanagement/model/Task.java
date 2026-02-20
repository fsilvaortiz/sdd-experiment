package com.taskmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Task entity representing a task in the task management system.
 * 
 * Validates Requirements:
 * - 1.2: Unique identifier assignment
 * - 1.3: Creation timestamp recording
 * - 6.1: Durable persistence
 */
@Entity
@Table(name = "tasks")
public class Task {
    
    /**
     * Unique identifier for the task.
     * Auto-generated using database identity strategy.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Description of the task.
     * Cannot be null or blank.
     */
    @Column(nullable = false)
    @NotNull(message = "Description cannot be null")
    @NotBlank(message = "Description cannot be empty")
    private String description;
    
    /**
     * Completion status of the task.
     * Defaults to false (not completed).
     */
    @Column(nullable = false)
    private boolean completed = false;
    
    /**
     * Timestamp when the task was created.
     * Automatically set on entity creation and cannot be updated.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * JPA lifecycle callback to set createdAt timestamp before persisting.
     * Ensures createdAt is always set automatically on task creation.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public Task() {
    }
    
    public Task(Long id, String description, boolean completed, LocalDateTime createdAt) {
        this.id = id;
        this.description = description;
        this.completed = completed;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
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
