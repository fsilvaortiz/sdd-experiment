package com.example.taskapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.taskapi.dto.CreateTaskRequest;
import com.example.taskapi.exception.TaskNotFoundException;
import com.example.taskapi.model.Task;
import com.example.taskapi.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = new Task();
        sampleTask.setId(1L);
        sampleTask.setTitle("Test Task");
        sampleTask.setDescription("Test Description");
        sampleTask.setCompleted(false);
        sampleTask.setCreatedAt(LocalDateTime.now());
    }

    // --- US1: createTask tests ---

    @Test
    void createTask_withTitleAndDescription_returnsSavedTask() {
        CreateTaskRequest request = new CreateTaskRequest("Test Task", "Test Description");
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task result = taskService.createTask(request);

        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertFalse(result.isCompleted());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_withTitleOnly_returnsSavedTask() {
        CreateTaskRequest request = new CreateTaskRequest("Test Task", null);
        Task taskNoDesc = new Task();
        taskNoDesc.setId(2L);
        taskNoDesc.setTitle("Test Task");
        taskNoDesc.setDescription(null);
        taskNoDesc.setCompleted(false);
        taskNoDesc.setCreatedAt(LocalDateTime.now());
        when(taskRepository.save(any(Task.class))).thenReturn(taskNoDesc);

        Task result = taskService.createTask(request);

        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        assertNull(result.getDescription());
        verify(taskRepository).save(any(Task.class));
    }

    // --- US1: getAllTasks tests ---

    @Test
    void getAllTasks_returnsListOfTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
    }

    @Test
    void getAllTasks_emptyRepository_returnsEmptyList() {
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());

        List<Task> result = taskService.getAllTasks();

        assertTrue(result.isEmpty());
    }

    // --- US2: getTaskById tests ---

    @Test
    void getTaskById_existingId_returnsTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        Task result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Task", result.getTitle());
    }

    @Test
    void getTaskById_nonExistentId_throwsTaskNotFoundException() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class,
                () -> taskService.getTaskById(999L));
    }

    // --- US2: completeTask tests ---

    @Test
    void completeTask_incompleteTask_setsCompletedTrue() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task result = taskService.completeTask(1L);

        assertTrue(result.isCompleted());
        verify(taskRepository).save(sampleTask);
    }

    @Test
    void completeTask_alreadyCompleted_returnsUnchanged() {
        sampleTask.setCompleted(true);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        Task result = taskService.completeTask(1L);

        assertTrue(result.isCompleted());
    }

    @Test
    void completeTask_nonExistentId_throwsTaskNotFoundException() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class,
                () -> taskService.completeTask(999L));
    }

    // --- US3: deleteTask tests ---

    @Test
    void deleteTask_existingId_deletesSuccessfully() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(sampleTask);
    }

    @Test
    void deleteTask_nonExistentId_throwsTaskNotFoundException() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class,
                () -> taskService.deleteTask(999L));
    }
}
