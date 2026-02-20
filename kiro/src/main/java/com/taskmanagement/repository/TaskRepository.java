package com.taskmanagement.repository;

import com.taskmanagement.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Task entity.
 * Spring Data JPA provides automatic implementations.
 * 
 * Validates Requirements:
 * - 6.1: Persist tasks in durable storage
 * - 6.2: Persist task updates
 * - 6.3: Remove tasks from storage
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
}
