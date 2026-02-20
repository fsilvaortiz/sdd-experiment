package com.taskmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.dto.ErrorResponse;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for TaskController endpoints.
 * 
 * Validates Requirements:
 * - 1.4: Return created task with HTTP 201
 * - 1.5: Return error with HTTP 400 for null description
 * - 1.6: Return error with HTTP 400 for empty description
 * - 5.3: Return error with HTTP 400 for invalid JSON
 * - 2.1: List all tasks with HTTP 200
 * - 2.2: Include all required fields in task responses
 * - 2.3: Return empty list when no tasks exist
 * - 3.1, 3.2: Complete task with valid ID
 * - 3.3: Return 404 for non-existent task on complete
 * - 3.4: Idempotency of complete operation
 * - 4.1, 4.2: Delete task with valid ID returns 204
 * - 4.3: Return 404 for non-existent task on delete
 * - 4.4: Deleted task not in list
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TaskRepository taskRepository;
    
    /**
     * Clean up the database after each test to ensure test isolation.
     */
    @AfterEach
    void cleanUp() {
        taskRepository.deleteAll();
    }
    
    /**
     * Test creating a task with a valid description.
     * Should return HTTP 201 Created with the task details.
     * 
     * Validates: Requirement 1.4
     */
    @Test
    void shouldCreateTaskWithValidDescription() throws Exception {
        String requestBody = "{\"description\":\"Buy groceries\"}";
        
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.description").value("Buy groceries"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn();
        
        // Additional verification
        String responseBody = result.getResponse().getContentAsString();
        TaskResponse response = objectMapper.readValue(responseBody, TaskResponse.class);
        
        assertThat(response.getId()).isNotNull();
        assertThat(response.getDescription()).isEqualTo("Buy groceries");
        assertThat(response.isCompleted()).isFalse();
        assertThat(response.getCreatedAt()).isNotNull();
    }
    
    /**
     * Test creating a task with null description.
     * Should return HTTP 400 Bad Request with error message.
     * 
     * Validates: Requirement 1.5
     */
    @Test
    void shouldReturn400WhenDescriptionIsNull() throws Exception {
        String requestBody = "{}";
        
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        
        // Verify error message is descriptive
        String responseBody = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(400);
        assertThat(errorResponse.getMessage()).isNotBlank();
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }
    
    /**
     * Test creating a task with empty description.
     * Should return HTTP 400 Bad Request with error message.
     * 
     * Validates: Requirement 1.6
     */
    @Test
    void shouldReturn400WhenDescriptionIsEmpty() throws Exception {
        String requestBody = "{\"description\":\"\"}";
        
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        
        // Verify error message is descriptive
        String responseBody = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(400);
        assertThat(errorResponse.getMessage()).isNotBlank();
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }
    
    /**
     * Test creating a task with invalid JSON format.
     * Should return HTTP 400 Bad Request with "Invalid JSON format" message.
     * 
     * Validates: Requirement 5.3
     */
    @Test
    void shouldReturn400WhenJsonIsInvalid() throws Exception {
        String invalidJson = "{invalid json";
        
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid JSON format"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        
        // Verify error response structure
        String responseBody = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(400);
        assertThat(errorResponse.getMessage()).isEqualTo("Invalid JSON format");
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }
    
    /**
     * Test retrieving all tasks when no tasks exist.
     * Should return HTTP 200 OK with an empty list.
     * 
     * Validates: Requirement 2.3
     */
    @Test
    void shouldReturnEmptyListWhenNoTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
    
    /**
     * Test retrieving all tasks when tasks exist.
     * Should return HTTP 200 OK with a list containing all tasks.
     * 
     * Validates: Requirement 2.1
     */
    @Test
    void shouldReturnAllExistingTasks() throws Exception {
        // Create two tasks
        String task1 = "{\"description\":\"Task 1\"}";
        String task2 = "{\"description\":\"Task 2\"}";
        
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(task1))
                .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(task2))
                .andExpect(status().isCreated());
        
        // Retrieve all tasks
        MvcResult result = mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andReturn();
        
        // Verify the tasks are in the response
        String responseBody = result.getResponse().getContentAsString();
        assertThat(responseBody).contains("Task 1");
        assertThat(responseBody).contains("Task 2");
    }
    
    /**
     * Test that all required fields are present in task responses.
     * Should include id, description, completed, and createdAt fields.
     * 
     * Validates: Requirement 2.2
     */
    @Test
    void shouldIncludeAllRequiredFieldsInTaskResponse() throws Exception {
        // Create a task
        String requestBody = "{\"description\":\"Test task with all fields\"}";
        
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated());
        
        // Retrieve all tasks and verify all fields are present
        MvcResult result = mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].description").exists())
                .andExpect(jsonPath("$[0].completed").exists())
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andReturn();
        
        // Additional verification using ObjectMapper
        String responseBody = result.getResponse().getContentAsString();
        TaskResponse[] tasks = objectMapper.readValue(responseBody, TaskResponse[].class);
        
        assertThat(tasks).hasSize(1);
        TaskResponse task = tasks[0];
        assertThat(task.getId()).isNotNull();
        assertThat(task.getDescription()).isEqualTo("Test task with all fields");
        assertThat(task.isCompleted()).isFalse();
        assertThat(task.getCreatedAt()).isNotNull();
    }
    
    /**
     * Test completing a task with a valid ID.
     * Should return HTTP 200 OK with the completed task.
     * 
     * Validates: Requirements 3.1, 3.2
     */
    @Test
    void shouldCompleteTaskWithValidId() throws Exception {
        // Create a task first
        String createRequestBody = "{\"description\":\"Task to complete\"}";
        
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody))
                .andExpect(status().isCreated())
                .andReturn();
        
        String createResponseBody = createResult.getResponse().getContentAsString();
        TaskResponse createdTask = objectMapper.readValue(createResponseBody, TaskResponse.class);
        Long taskId = createdTask.getId();
        
        // Complete the task
        MvcResult completeResult = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/tasks/" + taskId + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.description").value("Task to complete"))
                .andExpect(jsonPath("$.completed").value(true))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn();
        
        // Verify the response
        String completeResponseBody = completeResult.getResponse().getContentAsString();
        TaskResponse completedTask = objectMapper.readValue(completeResponseBody, TaskResponse.class);
        
        assertThat(completedTask.getId()).isEqualTo(taskId);
        assertThat(completedTask.getDescription()).isEqualTo("Task to complete");
        assertThat(completedTask.isCompleted()).isTrue();
        assertThat(completedTask.getCreatedAt()).isEqualTo(createdTask.getCreatedAt());
    }
    
    /**
     * Test completing a task with a non-existent ID.
     * Should return HTTP 404 Not Found with error message.
     * 
     * Validates: Requirement 3.3
     */
    @Test
    void shouldReturn404WhenCompletingNonExistentTask() throws Exception {
        Long nonExistentId = 999999L;
        
        MvcResult result = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/tasks/" + nonExistentId + "/complete"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        
        // Verify error response
        String responseBody = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(404);
        assertThat(errorResponse.getMessage()).contains("not found");
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }
    
    /**
     * Test idempotency of completing a task.
     * Completing the same task twice should produce the same result.
     * 
     * Validates: Requirement 3.4
     */
    @Test
    void shouldBeIdempotentWhenCompletingTaskMultipleTimes() throws Exception {
        // Create a task
        String createRequestBody = "{\"description\":\"Idempotent task\"}";
        
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody))
                .andExpect(status().isCreated())
                .andReturn();
        
        String createResponseBody = createResult.getResponse().getContentAsString();
        TaskResponse createdTask = objectMapper.readValue(createResponseBody, TaskResponse.class);
        Long taskId = createdTask.getId();
        
        // Complete the task the first time
        MvcResult firstCompleteResult = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/tasks/" + taskId + "/complete"))
                .andExpect(status().isOk())
                .andReturn();
        
        String firstCompleteResponseBody = firstCompleteResult.getResponse().getContentAsString();
        TaskResponse firstCompletedTask = objectMapper.readValue(firstCompleteResponseBody, TaskResponse.class);
        
        assertThat(firstCompletedTask.isCompleted()).isTrue();
        
        // Complete the task the second time (idempotency test)
        MvcResult secondCompleteResult = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/tasks/" + taskId + "/complete"))
                .andExpect(status().isOk())
                .andReturn();
        
        String secondCompleteResponseBody = secondCompleteResult.getResponse().getContentAsString();
        TaskResponse secondCompletedTask = objectMapper.readValue(secondCompleteResponseBody, TaskResponse.class);
        
        // Verify both responses are identical
        assertThat(secondCompletedTask.getId()).isEqualTo(firstCompletedTask.getId());
        assertThat(secondCompletedTask.getDescription()).isEqualTo(firstCompletedTask.getDescription());
        assertThat(secondCompletedTask.isCompleted()).isTrue();
        assertThat(secondCompletedTask.isCompleted()).isEqualTo(firstCompletedTask.isCompleted());
        assertThat(secondCompletedTask.getCreatedAt()).isEqualTo(firstCompletedTask.getCreatedAt());
        
        // Complete the task a third time to further verify idempotency
        MvcResult thirdCompleteResult = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/tasks/" + taskId + "/complete"))
                .andExpect(status().isOk())
                .andReturn();
        
        String thirdCompleteResponseBody = thirdCompleteResult.getResponse().getContentAsString();
        TaskResponse thirdCompletedTask = objectMapper.readValue(thirdCompleteResponseBody, TaskResponse.class);
        
        // Verify third response is also identical
        assertThat(thirdCompletedTask.getId()).isEqualTo(firstCompletedTask.getId());
        assertThat(thirdCompletedTask.getDescription()).isEqualTo(firstCompletedTask.getDescription());
        assertThat(thirdCompletedTask.isCompleted()).isTrue();
        assertThat(thirdCompletedTask.getCreatedAt()).isEqualTo(firstCompletedTask.getCreatedAt());
    }

    /**
     * Test deleting a task with a valid ID.
     * Should return HTTP 204 No Content.
     *
     * Validates: Requirements 4.1, 4.2
     */
    @Test
    void shouldDeleteTaskWithValidId() throws Exception {
        // Create a task first
        String createRequestBody = "{\"description\":\"Task to delete\"}";

        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody))
                .andExpect(status().isCreated())
                .andReturn();

        String createResponseBody = createResult.getResponse().getContentAsString();
        TaskResponse createdTask = objectMapper.readValue(createResponseBody, TaskResponse.class);
        Long taskId = createdTask.getId();

        // Delete the task
        MvcResult deleteResult = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent())
                .andReturn();

        // Verify response body is empty
        String deleteResponseBody = deleteResult.getResponse().getContentAsString();
        assertThat(deleteResponseBody).isEmpty();
    }

    /**
     * Test deleting a task with a non-existent ID.
     * Should return HTTP 404 Not Found with error message.
     *
     * Validates: Requirement 4.3
     */
    @Test
    void shouldReturn404WhenDeletingNonExistentTask() throws Exception {
        Long nonExistentId = 999999L;

        MvcResult result = mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .delete("/api/tasks/" + nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();

        // Verify error response
        String responseBody = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(responseBody, ErrorResponse.class);

        assertThat(errorResponse.getStatus()).isEqualTo(404);
        assertThat(errorResponse.getMessage()).contains("not found");
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }

    /**
     * Test that a deleted task does not appear in GET list.
     * Should verify the task is removed from the system.
     *
     * Validates: Requirement 4.4
     */
    @Test
    void shouldNotReturnDeletedTaskInList() throws Exception {
        // Create two tasks
        String task1 = "{\"description\":\"Task 1\"}";
        String task2 = "{\"description\":\"Task 2\"}";

        MvcResult createResult1 = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(task1))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult createResult2 = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(task2))
                .andExpect(status().isCreated())
                .andReturn();

        String createResponseBody1 = createResult1.getResponse().getContentAsString();
        TaskResponse createdTask1 = objectMapper.readValue(createResponseBody1, TaskResponse.class);
        Long taskId1 = createdTask1.getId();

        String createResponseBody2 = createResult2.getResponse().getContentAsString();
        TaskResponse createdTask2 = objectMapper.readValue(createResponseBody2, TaskResponse.class);
        Long taskId2 = createdTask2.getId();

        // Verify both tasks are in the list
        MvcResult listResult1 = mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andReturn();

        // Delete the first task
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/tasks/" + taskId1))
                .andExpect(status().isNoContent());

        // Verify only the second task remains in the list
        MvcResult listResult2 = mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn();

        String listResponseBody = listResult2.getResponse().getContentAsString();
        TaskResponse[] tasks = objectMapper.readValue(listResponseBody, TaskResponse[].class);

        assertThat(tasks).hasSize(1);
        assertThat(tasks[0].getId()).isEqualTo(taskId2);
        assertThat(tasks[0].getDescription()).isEqualTo("Task 2");

        // Verify the deleted task cannot be retrieved by ID
        mockMvc.perform(get("/api/tasks/" + taskId1))
                .andExpect(status().isNotFound());
    }
}
