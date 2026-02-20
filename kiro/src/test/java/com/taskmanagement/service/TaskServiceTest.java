package com.taskmanagement.service;

import com.taskmanagement.exception.TaskNotFoundException;
import com.taskmanagement.model.Task;
import com.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService.
 * Tests all methods with valid and invalid cases, mocking TaskRepository.
 * 
 * Validates Requirements:
 * - 1.1: Create tasks with non-completed status
 * - 2.1: Retrieve all tasks
 * - 3.1: Update task completion status
 * - 3.3: Handle non-existent task IDs in complete operations
 * - 4.1: Delete tasks
 * - 4.3: Handle non-existent task IDs in delete operations
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    
    @Mock
    private TaskRepository taskRepository;
    
    @InjectMocks
    private TaskService taskService;
    
    private Task sampleTask;
    
    @BeforeEach
    void setUp() {
        sampleTask = new Task();
        sampleTask.setId(1L);
        sampleTask.setDescription("Sample task");
        sampleTask.setCompleted(false);
        sampleTask.setCreatedAt(LocalDateTime.now());
    }
    
    // ========== createTask Tests ==========
    
    /**
     * Test createTask with valid description - validates requirement 1.1
     */
    @Test
    void shouldCreateTaskWithValidDescription() {
        // Given
        String description = "New task";
        Task taskToSave = new Task();
        taskToSave.setDescription(description);
        taskToSave.setCompleted(false);
        
        Task savedTask = new Task();
        savedTask.setId(1L);
        savedTask.setDescription(description);
        savedTask.setCompleted(false);
        savedTask.setCreatedAt(LocalDateTime.now());
        
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);
        
        // When
        Task result = taskService.createTask(description);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getCreatedAt()).isNotNull();
        
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    /**
     * Test createTask sets completed to false by default
     */
    @Test
    void shouldCreateTaskWithCompletedFalse() {
        // Given
        String description = "Task with default completed status";
        Task savedTask = new Task();
        savedTask.setId(2L);
        savedTask.setDescription(description);
        savedTask.setCompleted(false);
        savedTask.setCreatedAt(LocalDateTime.now());
        
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);
        
        // When
        Task result = taskService.createTask(description);
        
        // Then
        assertThat(result.isCompleted()).isFalse();
        verify(taskRepository).save(argThat(task -> 
            !task.isCompleted() && task.getDescription().equals(description)
        ));
    }
    
    /**
     * Test createTask with long description
     */
    @Test
    void shouldCreateTaskWithLongDescription() {
        // Given
        String longDescription = "A".repeat(200);
        Task savedTask = new Task();
        savedTask.setId(3L);
        savedTask.setDescription(longDescription);
        savedTask.setCompleted(false);
        savedTask.setCreatedAt(LocalDateTime.now());
        
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);
        
        // When
        Task result = taskService.createTask(longDescription);
        
        // Then
        assertThat(result.getDescription()).isEqualTo(longDescription);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    // ========== getAllTasks Tests ==========
    
    /**
     * Test getAllTasks returns all tasks - validates requirement 2.1
     */
    @Test
    void shouldReturnAllTasks() {
        // Given
        Task task1 = new Task();
        task1.setId(1L);
        task1.setDescription("Task 1");
        task1.setCompleted(false);
        task1.setCreatedAt(LocalDateTime.now());
        
        Task task2 = new Task();
        task2.setId(2L);
        task2.setDescription("Task 2");
        task2.setCompleted(true);
        task2.setCreatedAt(LocalDateTime.now());
        
        List<Task> tasks = Arrays.asList(task1, task2);
        when(taskRepository.findAll()).thenReturn(tasks);
        
        // When
        List<Task> result = taskService.getAllTasks();
        
        // Then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(task1, task2);
        verify(taskRepository, times(1)).findAll();
    }
    
    /**
     * Test getAllTasks returns empty list when no tasks exist
     */
    @Test
    void shouldReturnEmptyListWhenNoTasks() {
        // Given
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());
        
        // When
        List<Task> result = taskService.getAllTasks();
        
        // Then
        assertThat(result).isEmpty();
        verify(taskRepository, times(1)).findAll();
    }
    
    /**
     * Test getAllTasks returns single task
     */
    @Test
    void shouldReturnSingleTask() {
        // Given
        List<Task> tasks = Collections.singletonList(sampleTask);
        when(taskRepository.findAll()).thenReturn(tasks);
        
        // When
        List<Task> result = taskService.getAllTasks();
        
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(sampleTask);
        verify(taskRepository, times(1)).findAll();
    }
    
    // ========== completeTask Tests ==========
    
    /**
     * Test completeTask with valid ID - validates requirement 3.1
     */
    @Test
    void shouldCompleteTaskWithValidId() {
        // Given
        Long taskId = 1L;
        Task taskToComplete = new Task();
        taskToComplete.setId(taskId);
        taskToComplete.setDescription("Task to complete");
        taskToComplete.setCompleted(false);
        taskToComplete.setCreatedAt(LocalDateTime.now());
        
        Task completedTask = new Task();
        completedTask.setId(taskId);
        completedTask.setDescription("Task to complete");
        completedTask.setCompleted(true);
        completedTask.setCreatedAt(taskToComplete.getCreatedAt());
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(taskToComplete));
        when(taskRepository.save(any(Task.class))).thenReturn(completedTask);
        
        // When
        Task result = taskService.completeTask(taskId);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(taskId);
        assertThat(result.isCompleted()).isTrue();
        assertThat(result.getDescription()).isEqualTo("Task to complete");
        
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(argThat(task -> task.isCompleted()));
    }
    
    /**
     * Test completeTask throws exception for non-existent ID - validates requirement 3.3
     */
    @Test
    void shouldThrowExceptionWhenCompletingNonExistentTask() {
        // Given
        Long nonExistentId = 999L;
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.completeTask(nonExistentId))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("Task not found with id: " + nonExistentId);
        
        verify(taskRepository, times(1)).findById(nonExistentId);
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    /**
     * Test completeTask is idempotent (completing already completed task)
     */
    @Test
    void shouldCompleteAlreadyCompletedTask() {
        // Given
        Long taskId = 1L;
        Task alreadyCompletedTask = new Task();
        alreadyCompletedTask.setId(taskId);
        alreadyCompletedTask.setDescription("Already completed");
        alreadyCompletedTask.setCompleted(true);
        alreadyCompletedTask.setCreatedAt(LocalDateTime.now());
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(alreadyCompletedTask));
        when(taskRepository.save(any(Task.class))).thenReturn(alreadyCompletedTask);
        
        // When
        Task result = taskService.completeTask(taskId);
        
        // Then
        assertThat(result.isCompleted()).isTrue();
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    /**
     * Test completeTask preserves other task fields
     */
    @Test
    void shouldPreserveOtherFieldsWhenCompleting() {
        // Given
        Long taskId = 5L;
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        String description = "Important task";
        
        Task taskToComplete = new Task();
        taskToComplete.setId(taskId);
        taskToComplete.setDescription(description);
        taskToComplete.setCompleted(false);
        taskToComplete.setCreatedAt(createdAt);
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(taskToComplete));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        Task result = taskService.completeTask(taskId);
        
        // Then
        assertThat(result.getId()).isEqualTo(taskId);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.getCreatedAt()).isEqualTo(createdAt);
        assertThat(result.isCompleted()).isTrue();
    }
    
    // ========== deleteTask Tests ==========
    
    /**
     * Test deleteTask with valid ID - validates requirement 4.1
     */
    @Test
    void shouldDeleteTaskWithValidId() {
        // Given
        Long taskId = 1L;
        when(taskRepository.existsById(taskId)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(taskId);
        
        // When
        taskService.deleteTask(taskId);
        
        // Then
        verify(taskRepository, times(1)).existsById(taskId);
        verify(taskRepository, times(1)).deleteById(taskId);
    }
    
    /**
     * Test deleteTask throws exception for non-existent ID - validates requirement 4.3
     */
    @Test
    void shouldThrowExceptionWhenDeletingNonExistentTask() {
        // Given
        Long nonExistentId = 999L;
        when(taskRepository.existsById(nonExistentId)).thenReturn(false);
        
        // When & Then
        assertThatThrownBy(() -> taskService.deleteTask(nonExistentId))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessageContaining("Task not found with id: " + nonExistentId);
        
        verify(taskRepository, times(1)).existsById(nonExistentId);
        verify(taskRepository, never()).deleteById(anyLong());
    }
    
    /**
     * Test deleteTask with ID zero
     */
    @Test
    void shouldThrowExceptionWhenDeletingTaskWithIdZero() {
        // Given
        Long zeroId = 0L;
        when(taskRepository.existsById(zeroId)).thenReturn(false);
        
        // When & Then
        assertThatThrownBy(() -> taskService.deleteTask(zeroId))
            .isInstanceOf(TaskNotFoundException.class);
        
        verify(taskRepository, times(1)).existsById(zeroId);
        verify(taskRepository, never()).deleteById(anyLong());
    }
    
    /**
     * Test deleteTask with negative ID
     */
    @Test
    void shouldThrowExceptionWhenDeletingTaskWithNegativeId() {
        // Given
        Long negativeId = -1L;
        when(taskRepository.existsById(negativeId)).thenReturn(false);
        
        // When & Then
        assertThatThrownBy(() -> taskService.deleteTask(negativeId))
            .isInstanceOf(TaskNotFoundException.class);
        
        verify(taskRepository, times(1)).existsById(negativeId);
        verify(taskRepository, never()).deleteById(anyLong());
    }
    
    // ========== findById Tests ==========
    
    /**
     * Test findById with valid ID
     */
    @Test
    void shouldFindTaskById() {
        // Given
        Long taskId = 1L;
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(sampleTask));
        
        // When
        Optional<Task> result = taskService.findById(taskId);
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(sampleTask);
        verify(taskRepository, times(1)).findById(taskId);
    }
    
    /**
     * Test findById returns empty for non-existent ID
     */
    @Test
    void shouldReturnEmptyWhenTaskNotFound() {
        // Given
        Long nonExistentId = 999L;
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        
        // When
        Optional<Task> result = taskService.findById(nonExistentId);
        
        // Then
        assertThat(result).isEmpty();
        verify(taskRepository, times(1)).findById(nonExistentId);
    }
    
    /**
     * Test findById with null ID
     */
    @Test
    void shouldReturnEmptyWhenFindingByNullId() {
        // Given
        when(taskRepository.findById(null)).thenReturn(Optional.empty());
        
        // When
        Optional<Task> result = taskService.findById(null);
        
        // Then
        assertThat(result).isEmpty();
        verify(taskRepository, times(1)).findById(null);
    }
}
