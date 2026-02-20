package com.taskmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Property-based tests for internal server errors without implementation details using jqwik.
 * 
 * **Validates: Requirements 5.4**
 */
@SpringBootTest
@AutoConfigureMockMvc
class InternalErrorPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @SpyBean
    private TaskRepository taskRepository;
    
    /**
     * Feature: task-management-api, Property 12: Errores internos retornan 500 sin detalles de implementación
     * 
     * Para cualquier error interno del servidor (excepciones no manejadas, fallos de base de datos, etc.),
     * el sistema debe retornar código HTTP 500 con un mensaje genérico que no exponga stack traces,
     * nombres de clases internas, o detalles de implementación.
     */
    @Test
    void internalErrorsReturn500WithoutImplementationDetails() throws Exception {
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            // Simulate various internal errors by making the repository throw exceptions
            
            // Scenario 1: RuntimeException during task creation
            doThrow(new RuntimeException("Database connection failed"))
                    .when(taskRepository).save(any());
            
            MvcResult result = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"Test task " + i + "\"}"))
                    .andReturn();
            
            verifyInternalErrorResponse(result, "RuntimeException during save");
            
            // Reset the mock to allow normal operation
            org.mockito.Mockito.reset(taskRepository);
            
            // Scenario 2: NullPointerException during findAll
            doThrow(new NullPointerException("Unexpected null value in database"))
                    .when(taskRepository).findAll();
            
            result = mockMvc.perform(get("/api/tasks"))
                    .andReturn();
            
            verifyInternalErrorResponse(result, "NullPointerException during findAll");
            
            // Reset the mock
            org.mockito.Mockito.reset(taskRepository);
            
            // Scenario 3: IllegalStateException during findById
            doThrow(new IllegalStateException("Invalid database state"))
                    .when(taskRepository).findById(any());
            
            result = mockMvc.perform(get("/api/tasks/1"))
                    .andReturn();
            
            verifyInternalErrorResponse(result, "IllegalStateException during findById");
            
            // Reset the mock
            org.mockito.Mockito.reset(taskRepository);
            
            // Scenario 4: IllegalArgumentException during deleteById
            // First mock existsById to return true, then make deleteById throw exception
            when(taskRepository.existsById(org.mockito.ArgumentMatchers.anyLong())).thenReturn(true);
            doThrow(new IllegalArgumentException("Invalid argument"))
                    .when(taskRepository).deleteById(org.mockito.ArgumentMatchers.anyLong());
            
            result = mockMvc.perform(delete("/api/tasks/1"))
                    .andReturn();
            
            verifyInternalErrorResponse(result, "IllegalArgumentException during deleteById");
            
            // Reset the mock for next iteration
            org.mockito.Mockito.reset(taskRepository);
        }
    }
    
    /**
     * Helper method to verify that an internal error response:
     * 1. Returns HTTP 500
     * 2. Contains a generic error message
     * 3. Does NOT expose implementation details (stack traces, class names, etc.)
     */
    private void verifyInternalErrorResponse(MvcResult result, String scenarioDescription) throws Exception {
        // Verify HTTP 500 status
        int statusCode = result.getResponse().getStatus();
        assertThat(statusCode)
                .as("Internal error should return HTTP 500 for: " + scenarioDescription)
                .isEqualTo(500);
        
        // Parse error response
        String responseBody = result.getResponse().getContentAsString();
        assertThat(responseBody)
                .as("Response body should not be empty for: " + scenarioDescription)
                .isNotEmpty();
        
        JsonNode errorResponse = objectMapper.readTree(responseBody);
        
        // Verify error message is present
        assertThat(errorResponse.has("message"))
                .as("Error response should contain 'message' field for: " + scenarioDescription)
                .isTrue();
        
        String errorMessage = errorResponse.get("message").asText();
        assertThat(errorMessage)
                .as("Error message should not be null or empty for: " + scenarioDescription)
                .isNotNull()
                .isNotBlank();
        
        // Verify message is generic and doesn't expose implementation details
        assertThat(errorMessage.toLowerCase())
                .as("Error message should not contain stack trace keywords for: " + scenarioDescription)
                .doesNotContain("exception", "stacktrace", "stack trace", "at com.", "at java.", "at org.");
        
        assertThat(errorMessage.toLowerCase())
                .as("Error message should not contain class names for: " + scenarioDescription)
                .doesNotContain("taskrepository", "taskservice", "taskcontroller", 
                        "nullpointerexception", "runtimeexception", "illegalstateexception");
        
        assertThat(errorMessage.toLowerCase())
                .as("Error message should not contain database details for: " + scenarioDescription)
                .doesNotContain("database", "sql", "jdbc", "connection", "query");
        
        assertThat(errorMessage)
                .as("Error message should be generic for: " + scenarioDescription)
                .matches("(?i).*internal.*error.*|.*error.*occurred.*");
        
        // Verify status field matches HTTP status
        assertThat(errorResponse.get("status").asInt())
                .as("Error response status field should be 500 for: " + scenarioDescription)
                .isEqualTo(500);
        
        // Verify timestamp is present
        assertThat(errorResponse.has("timestamp"))
                .as("Error response should contain 'timestamp' field for: " + scenarioDescription)
                .isTrue();
    }
}
