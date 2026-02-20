package com.taskmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.jqwik.api.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static net.jqwik.api.Arbitraries.strings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for round-trip persistence of task updates using jqwik.
 * 
 * **Validates: Requirements 6.2**
 */
@SpringBootTest
@AutoConfigureMockMvc
class UpdateRoundTripPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 14: Round-trip de persistencia en actualización
     * 
     * Para cualquier tarea existente, después de completarla, recuperar esa tarea por su ID
     * debe retornar una tarea con completed=true y todos los demás campos sin cambios.
     */
    @Test
    void updateRoundTripPreservesData() throws Exception {
        // Define the property using jqwik's API
        Arbitrary<String> descriptions = strings()
                .alpha()
                .numeric()
                .withChars(' ', '-', '_', '.', ',')
                .ofMinLength(1)
                .ofMaxLength(255)
                .filter(s -> !s.isBlank());
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            String description = descriptions.sample();
            
            // Create a task first
            String requestBody = String.format("{\"description\":\"%s\"}", 
                    escapeJson(description));
            
            MvcResult createResult = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andReturn();
            
            // Parse the created task
            String createResponseBody = createResult.getResponse().getContentAsString();
            JsonNode createdTask = objectMapper.readTree(createResponseBody);
            long taskId = createdTask.get("id").asLong();
            String originalCreatedAt = createdTask.get("createdAt").asText();
            
            // Complete the task
            MvcResult completeResult = mockMvc.perform(put("/api/tasks/" + taskId + "/complete"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String completeResponseBody = completeResult.getResponse().getContentAsString();
            JsonNode completedTask = objectMapper.readTree(completeResponseBody);
            
            // Retrieve the task by ID to verify persistence
            MvcResult getResult = mockMvc.perform(get("/api/tasks/" + taskId))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String getResponseBody = getResult.getResponse().getContentAsString();
            JsonNode retrievedTask = objectMapper.readTree(getResponseBody);
            
            // Verify completed status is true
            assertThat(retrievedTask.get("completed").asBoolean())
                    .as("Retrieved task should be completed")
                    .isTrue();
            
            // Verify all other fields remain unchanged
            assertThat(retrievedTask.get("id").asLong())
                    .as("Task ID should remain the same")
                    .isEqualTo(taskId);
            
            assertThat(retrievedTask.get("description").asText())
                    .as("Task description should remain the same")
                    .isEqualTo(description);
            
            assertThat(retrievedTask.get("createdAt").asText())
                    .as("Task createdAt should remain the same")
                    .isEqualTo(originalCreatedAt);
            
            // Verify the retrieved task matches the completed task response
            assertThat(retrievedTask.get("completed").asBoolean())
                    .as("Retrieved task completed status should match the update response")
                    .isEqualTo(completedTask.get("completed").asBoolean());
            
            assertThat(retrievedTask.get("description").asText())
                    .as("Retrieved task description should match the update response")
                    .isEqualTo(completedTask.get("description").asText());
        }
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
