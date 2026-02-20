package com.taskmanagement;

import com.taskmanagement.dto.CreateTaskRequest;
import com.taskmanagement.dto.TaskResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration tests for the Task Management API.
 * 
 * Tests the complete CRUD workflow using real HTTP requests and H2 database.
 * 
 * Validates Requirements:
 * - 1.1: Create tasks
 * - 2.1: List tasks
 * - 3.1: Complete tasks
 * - 4.1: Delete tasks
 * - 6.1, 6.2, 6.3: Persistence across operations
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    /**
     * Test the complete CRUD workflow: create → list → complete → delete.
     * 
     * Validates: Requirements 1.1, 2.1, 3.1, 4.1, 6.1, 6.2, 6.3
     */
    @Test
    void fullCrudWorkflow() {
        // Create a task
        CreateTaskRequest createRequest = new CreateTaskRequest("Integration test task");
        ResponseEntity<TaskResponse> createResponse = restTemplate.postForEntity(
                "/api/tasks",
                createRequest,
                TaskResponse.class
        );
        
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().getDescription()).isEqualTo("Integration test task");
        assertThat(createResponse.getBody().isCompleted()).isFalse();
        
        Long taskId = createResponse.getBody().getId();
        assertThat(taskId).isNotNull();
        
        // List all tasks - should contain the created task
        ResponseEntity<TaskResponse[]> listResponse = restTemplate.getForEntity(
                "/api/tasks",
                TaskResponse[].class
        );
        
        assertThat(listResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResponse.getBody()).isNotNull();
        assertThat(listResponse.getBody()).hasSizeGreaterThanOrEqualTo(1);
        
        boolean taskFound = false;
        for (TaskResponse task : listResponse.getBody()) {
            if (task.getId().equals(taskId)) {
                taskFound = true;
                assertThat(task.getDescription()).isEqualTo("Integration test task");
                assertThat(task.isCompleted()).isFalse();
                break;
            }
        }
        assertThat(taskFound).isTrue();
        
        // Complete the task
        ResponseEntity<TaskResponse> completeResponse = restTemplate.exchange(
                "/api/tasks/" + taskId + "/complete",
                org.springframework.http.HttpMethod.PUT,
                null,
                TaskResponse.class
        );
        
        assertThat(completeResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(completeResponse.getBody()).isNotNull();
        assertThat(completeResponse.getBody().getId()).isEqualTo(taskId);
        assertThat(completeResponse.getBody().isCompleted()).isTrue();
        
        // Verify the task is completed in the list
        ResponseEntity<TaskResponse[]> listAfterComplete = restTemplate.getForEntity(
                "/api/tasks",
                TaskResponse[].class
        );
        
        assertThat(listAfterComplete.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listAfterComplete.getBody()).isNotNull();
        
        boolean completedTaskFound = false;
        for (TaskResponse task : listAfterComplete.getBody()) {
            if (task.getId().equals(taskId)) {
                completedTaskFound = true;
                assertThat(task.isCompleted()).isTrue();
                break;
            }
        }
        assertThat(completedTaskFound).isTrue();
        
        // Delete the task
        restTemplate.delete("/api/tasks/" + taskId);
        
        // Verify the task is no longer in the list
        ResponseEntity<TaskResponse[]> listAfterDelete = restTemplate.getForEntity(
                "/api/tasks",
                TaskResponse[].class
        );
        
        assertThat(listAfterDelete.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listAfterDelete.getBody()).isNotNull();
        
        boolean deletedTaskFound = false;
        for (TaskResponse task : listAfterDelete.getBody()) {
            if (task.getId().equals(taskId)) {
                deletedTaskFound = true;
                break;
            }
        }
        assertThat(deletedTaskFound).isFalse();
    }
}
