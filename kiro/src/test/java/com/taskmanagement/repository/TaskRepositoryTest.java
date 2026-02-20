package com.taskmanagement.repository;

import com.taskmanagement.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TaskRepository operations.
 * Tests basic CRUD operations and H2 persistence.
 * 
 * Validates Requirements:
 * - 6.1: Persist tasks in durable storage
 * - 6.2: Persist task updates
 * - 6.3: Remove tasks from storage
 */
@DataJpaTest
class TaskRepositoryTest {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    @BeforeEach
    void setUp() {
        // Clear database before each test
        taskRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
    }
    
    /**
     * Test save operation - validates requirement 6.1
     */
    @Test
    void shouldSaveTaskSuccessfully() {
        // Given
        Task task = new Task();
        task.setDescription("Test task");
        task.setCompleted(false);
        
        // When
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        entityManager.clear();
        
        // Then
        assertThat(savedTask).isNotNull();
        assertThat(savedTask.getId()).isNotNull();
        assertThat(savedTask.getDescription()).isEqualTo("Test task");
        assertThat(savedTask.isCompleted()).isFalse();
        assertThat(savedTask.getCreatedAt()).isNotNull();
        assertThat(savedTask.getCreatedAt()).isBefore(LocalDateTime.now().plusSeconds(1));
    }
    
    /**
     * Test save operation with completed task
     */
    @Test
    void shouldSaveCompletedTask() {
        // Given
        Task task = new Task();
        task.setDescription("Completed task");
        task.setCompleted(true);
        
        // When
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        
        // Then
        assertThat(savedTask.getId()).isNotNull();
        assertThat(savedTask.isCompleted()).isTrue();
    }

    /**
     * Test findAll operation - validates requirement 6.1
     */
    @Test
    void shouldFindAllTasks() {
        // Given
        Task task1 = new Task();
        task1.setDescription("Task 1");
        task1.setCompleted(false);
        
        Task task2 = new Task();
        task2.setDescription("Task 2");
        task2.setCompleted(true);
        
        taskRepository.save(task1);
        taskRepository.save(task2);
        entityManager.flush();
        entityManager.clear();
        
        // When
        List<Task> tasks = taskRepository.findAll();
        
        // Then
        assertThat(tasks).hasSize(2);
        assertThat(tasks).extracting(Task::getDescription)
            .containsExactlyInAnyOrder("Task 1", "Task 2");
    }
    
    /**
     * Test findAll with empty database
     */
    @Test
    void shouldReturnEmptyListWhenNoTasks() {
        // When
        List<Task> tasks = taskRepository.findAll();
        
        // Then
        assertThat(tasks).isEmpty();
    }
    
    /**
     * Test findById operation - validates requirement 6.1
     */
    @Test
    void shouldFindTaskById() {
        // Given
        Task task = new Task();
        task.setDescription("Find me");
        task.setCompleted(false);
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        entityManager.clear();
        
        // When
        Optional<Task> foundTask = taskRepository.findById(savedTask.getId());
        
        // Then
        assertThat(foundTask).isPresent();
        assertThat(foundTask.get().getId()).isEqualTo(savedTask.getId());
        assertThat(foundTask.get().getDescription()).isEqualTo("Find me");
        assertThat(foundTask.get().isCompleted()).isFalse();
        assertThat(foundTask.get().getCreatedAt()).isNotNull();
    }
    
    /**
     * Test findById with non-existent ID
     */
    @Test
    void shouldReturnEmptyWhenTaskNotFound() {
        // When
        Optional<Task> foundTask = taskRepository.findById(999L);
        
        // Then
        assertThat(foundTask).isEmpty();
    }
    
    /**
     * Test deleteById operation - validates requirement 6.3
     */
    @Test
    void shouldDeleteTaskById() {
        // Given
        Task task = new Task();
        task.setDescription("Delete me");
        task.setCompleted(false);
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        Long taskId = savedTask.getId();
        
        // When
        taskRepository.deleteById(taskId);
        entityManager.flush();
        entityManager.clear();
        
        // Then
        Optional<Task> deletedTask = taskRepository.findById(taskId);
        assertThat(deletedTask).isEmpty();
    }
    
    /**
     * Test deleteById does not affect other tasks
     */
    @Test
    void shouldDeleteOnlySpecifiedTask() {
        // Given
        Task task1 = new Task();
        task1.setDescription("Keep me");
        task1.setCompleted(false);
        
        Task task2 = new Task();
        task2.setDescription("Delete me");
        task2.setCompleted(false);
        
        Task savedTask1 = taskRepository.save(task1);
        Task savedTask2 = taskRepository.save(task2);
        entityManager.flush();
        
        // When
        taskRepository.deleteById(savedTask2.getId());
        entityManager.flush();
        entityManager.clear();
        
        // Then
        List<Task> remainingTasks = taskRepository.findAll();
        assertThat(remainingTasks).hasSize(1);
        assertThat(remainingTasks.get(0).getId()).isEqualTo(savedTask1.getId());
        assertThat(remainingTasks.get(0).getDescription()).isEqualTo("Keep me");
    }
    
    /**
     * Test update operation (save existing task) - validates requirement 6.2
     */
    @Test
    void shouldUpdateExistingTask() {
        // Given
        Task task = new Task();
        task.setDescription("Original description");
        task.setCompleted(false);
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        entityManager.clear();
        
        // When
        Task taskToUpdate = taskRepository.findById(savedTask.getId()).get();
        taskToUpdate.setDescription("Updated description");
        taskToUpdate.setCompleted(true);
        Task updatedTask = taskRepository.save(taskToUpdate);
        entityManager.flush();
        entityManager.clear();
        
        // Then
        Task verifyTask = taskRepository.findById(savedTask.getId()).get();
        assertThat(verifyTask.getDescription()).isEqualTo("Updated description");
        assertThat(verifyTask.isCompleted()).isTrue();
        assertThat(verifyTask.getCreatedAt()).isEqualTo(savedTask.getCreatedAt());
    }
    
    /**
     * Test persistence across multiple operations
     */
    @Test
    void shouldPersistTaskAcrossMultipleOperations() {
        // Given - Create
        Task task = new Task();
        task.setDescription("Persistent task");
        task.setCompleted(false);
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        entityManager.clear();
        Long taskId = savedTask.getId();
        
        // When - Read
        Task foundTask = taskRepository.findById(taskId).get();
        assertThat(foundTask.getDescription()).isEqualTo("Persistent task");
        
        // When - Update
        foundTask.setCompleted(true);
        taskRepository.save(foundTask);
        entityManager.flush();
        entityManager.clear();
        
        // Then - Verify update persisted
        Task updatedTask = taskRepository.findById(taskId).get();
        assertThat(updatedTask.isCompleted()).isTrue();
        assertThat(updatedTask.getDescription()).isEqualTo("Persistent task");
    }
    
    /**
     * Test that createdAt is immutable
     */
    @Test
    void shouldNotUpdateCreatedAtTimestamp() {
        // Given
        Task task = new Task();
        task.setDescription("Test immutable timestamp");
        task.setCompleted(false);
        Task savedTask = taskRepository.save(task);
        entityManager.flush();
        LocalDateTime originalCreatedAt = savedTask.getCreatedAt();
        entityManager.clear();
        
        // When - Try to update (createdAt should remain unchanged)
        Task taskToUpdate = taskRepository.findById(savedTask.getId()).get();
        taskToUpdate.setDescription("Updated");
        taskRepository.save(taskToUpdate);
        entityManager.flush();
        entityManager.clear();
        
        // Then
        Task verifyTask = taskRepository.findById(savedTask.getId()).get();
        assertThat(verifyTask.getCreatedAt()).isEqualTo(originalCreatedAt);
    }
}
