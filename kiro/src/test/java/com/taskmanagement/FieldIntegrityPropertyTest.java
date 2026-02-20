package com.taskmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.repository.TaskRepository;
import net.jqwik.api.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import static net.jqwik.api.Arbitraries.integers;
import static net.jqwik.api.Arbitraries.strings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for field integrity in task responses using jqwik.
 * 
 * **Validates: Requirements 2.2**
 */
@SpringBootTest
@AutoConfigureMockMvc
class FieldIntegrityPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TaskRepository taskRepository;
    
    /**
     * Feature: task-management-api, Property 4: Integridad de campos en respuestas
     * 
     * Para cualquier tarea retornada por el endpoint GET, la respuesta debe incluir
     * todos los campos requeridos: id (no nulo), description (no vacía), completed
     * (booleano), y createdAt (timestamp válido).
     */
    @Test
    void allReturnedTasksHaveRequiredFieldsWithValidValues() throws Exception {
        // Define arbitrary for number of tasks to create (1 to 20)
        Arbitrary<Integer> taskCounts = integers().between(1, 20);
        
        // Define arbitrary for task descriptions
        Arbitrary<String> descriptions = strings()
                .alpha()
                .numeric()
                .withChars(' ', '-', '_', '.', ',', '!', '?')
                .ofMinLength(1)
                .ofMaxLength(100)
                .filter(s -> !s.isBlank());
        
        // Run the property test 100 times
        for (int iteration = 0; iteration < 100; iteration++) {
            // Clean database before each iteration to ensure isolation
            taskRepository.deleteAll();
            
            int taskCount = taskCounts.sample();
            
            // Step 1: Create random tasks
            for (int i = 0; i < taskCount; i++) {
                String description = descriptions.sample();
                String requestBody = String.format("{\"description\":\"%s\"}", 
                        escapeJson(description));
                
                mockMvc.perform(post("/api/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                        .andExpect(status().isCreated());
            }
            
            // Step 2: Retrieve all tasks via GET /api/tasks
            MvcResult getResult = mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            // Parse the response
            String responseBody = getResult.getResponse().getContentAsString();
            JsonNode tasksArray = objectMapper.readTree(responseBody);
            
            // Step 3: Verify the response is an array
            assertThat(tasksArray.isArray())
                    .as("GET /api/tasks should return a JSON array")
                    .isTrue();
            
            // Step 4: Verify each task has all required fields with valid values
            assertThat(tasksArray.size())
                    .as("Should have created tasks in the response")
                    .isGreaterThan(0);
            
            for (JsonNode taskNode : tasksArray) {
                // Verify 'id' field exists and is not null
                assertThat(taskNode.has("id"))
                        .as("Task should have 'id' field")
                        .isTrue();
                
                assertThat(taskNode.get("id").isNull())
                        .as("Task 'id' field should not be null")
                        .isFalse();
                
                long taskId = taskNode.get("id").asLong();
                assertThat(taskId)
                        .as("Task 'id' should be a positive number")
                        .isPositive();
                
                // Verify 'description' field exists and is not empty
                assertThat(taskNode.has("description"))
                        .as("Task should have 'description' field")
                        .isTrue();
                
                assertThat(taskNode.get("description").isNull())
                        .as("Task 'description' field should not be null")
                        .isFalse();
                
                String description = taskNode.get("description").asText();
                assertThat(description)
                        .as("Task 'description' should not be empty or blank")
                        .isNotNull()
                        .isNotBlank();
                
                // Verify 'completed' field exists and is a boolean
                assertThat(taskNode.has("completed"))
                        .as("Task should have 'completed' field")
                        .isTrue();
                
                assertThat(taskNode.get("completed").isBoolean())
                        .as("Task 'completed' field should be a boolean")
                        .isTrue();
                
                boolean completed = taskNode.get("completed").asBoolean();
                // Verify it's a valid boolean value (true or false)
                assertThat(completed == true || completed == false)
                        .as("Task 'completed' should be either true or false")
                        .isTrue();
                
                // Verify 'createdAt' field exists and is a valid timestamp
                assertThat(taskNode.has("createdAt"))
                        .as("Task should have 'createdAt' field")
                        .isTrue();
                
                assertThat(taskNode.get("createdAt").isNull())
                        .as("Task 'createdAt' field should not be null")
                        .isFalse();
                
                String createdAtStr = taskNode.get("createdAt").asText();
                assertThat(createdAtStr)
                        .as("Task 'createdAt' should not be empty")
                        .isNotNull()
                        .isNotBlank();
                
                // Verify createdAt is a valid ISO-8601 timestamp
                assertThat(isValidTimestamp(createdAtStr))
                        .as("Task 'createdAt' should be a valid ISO-8601 timestamp: %s", createdAtStr)
                        .isTrue();
                
                // Verify createdAt is not in the future
                LocalDateTime createdAt = parseTimestamp(createdAtStr);
                assertThat(createdAt)
                        .as("Task 'createdAt' should not be in the future")
                        .isBeforeOrEqualTo(LocalDateTime.now().plusSeconds(1)); // Allow 1 second tolerance
            }
        }
    }
    
    /**
     * Helper method to validate if a string is a valid ISO-8601 timestamp.
     */
    private boolean isValidTimestamp(String timestamp) {
        try {
            parseTimestamp(timestamp);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    /**
     * Helper method to parse ISO-8601 timestamp.
     */
    private LocalDateTime parseTimestamp(String timestamp) {
        return LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_DATE_TIME);
    }
    
    /**
     * Helper method to escape JSON special characters.
     */
    private String escapeJson(String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
