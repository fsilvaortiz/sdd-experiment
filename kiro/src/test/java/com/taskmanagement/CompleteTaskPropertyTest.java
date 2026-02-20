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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for completing tasks using jqwik.
 * 
 * **Validates: Requirements 3.1, 3.2**
 */
@SpringBootTest
@AutoConfigureMockMvc
class CompleteTaskPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 5: Completar tarea actualiza estado
     * 
     * Para cualquier tarea existente con completed=false, cuando se envía una solicitud
     * PUT/PATCH para completarla, el sistema debe:
     * (1) actualizar completed=true,
     * (2) retornar la tarea actualizada, y
     * (3) retornar código HTTP 200.
     */
    @Test
    void completeTaskUpdatesStatus() throws Exception {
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
            
            // Verify initial state is not completed
            assertThat(createdTask.get("completed").asBoolean())
                    .as("Task should not be completed initially")
                    .isFalse();
            
            // Complete the task via PUT
            MvcResult completeResult = mockMvc.perform(put("/api/tasks/" + taskId + "/complete"))
                    .andExpect(status().isOk())  // (3) Verify HTTP 200
                    .andReturn();
            
            // Parse the completed task response
            String completeResponseBody = completeResult.getResponse().getContentAsString();
            JsonNode completedTask = objectMapper.readTree(completeResponseBody);
            
            // (1) Verify completed status is now true
            assertThat(completedTask.get("completed").asBoolean())
                    .as("Task should be completed after PUT request")
                    .isTrue();
            
            // (2) Verify the task is returned with all fields intact
            assertThat(completedTask.get("id").asLong())
                    .as("Task ID should remain the same")
                    .isEqualTo(taskId);
            
            assertThat(completedTask.get("description").asText())
                    .as("Task description should remain the same")
                    .isEqualTo(description);
            
            assertThat(completedTask.get("createdAt").asText())
                    .as("Task createdAt should remain the same")
                    .isEqualTo(createdTask.get("createdAt").asText());
        }
    }
    
    /**
     * Feature: task-management-api, Property 6: ID inexistente en complete retorna 404
     * 
     * Para cualquier ID que no corresponda a una tarea existente, intentar completar
     * esa tarea debe resultar en un error con código HTTP 404.
     */
    @Test
    void nonExistentIdReturns404() throws Exception {
        // Define the property using jqwik's API - generate random IDs
        Arbitrary<Long> nonExistentIds = Arbitraries.longs()
                .between(1000000L, 9999999L);  // Use large IDs unlikely to exist
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            Long nonExistentId = nonExistentIds.sample();
            
            // Attempt to complete a task with non-existent ID
            mockMvc.perform(put("/api/tasks/" + nonExistentId + "/complete"))
                    .andExpect(status().isNotFound());  // Verify HTTP 404
        }
    }
    
    /**
     * Feature: task-management-api, Property 7: Idempotencia de completar tareas
     * 
     * Para cualquier tarea, completarla múltiples veces debe producir el mismo resultado:
     * completed=true y los mismos valores en todos los demás campos. La segunda y
     * subsecuentes operaciones no deben cambiar el estado.
     */
    @Test
    void completeTaskIsIdempotent() throws Exception {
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
            
            // Complete the task the first time
            MvcResult firstCompleteResult = mockMvc.perform(put("/api/tasks/" + taskId + "/complete"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String firstCompleteResponseBody = firstCompleteResult.getResponse().getContentAsString();
            JsonNode firstCompletedTask = objectMapper.readTree(firstCompleteResponseBody);
            
            // Verify first completion worked
            assertThat(firstCompletedTask.get("completed").asBoolean())
                    .as("Task should be completed after first PUT request")
                    .isTrue();
            
            // Complete the task the second time (idempotency test)
            MvcResult secondCompleteResult = mockMvc.perform(put("/api/tasks/" + taskId + "/complete"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String secondCompleteResponseBody = secondCompleteResult.getResponse().getContentAsString();
            JsonNode secondCompletedTask = objectMapper.readTree(secondCompleteResponseBody);
            
            // Verify idempotency: all fields should be identical
            assertThat(secondCompletedTask.get("id").asLong())
                    .as("Task ID should remain the same")
                    .isEqualTo(firstCompletedTask.get("id").asLong());
            
            assertThat(secondCompletedTask.get("description").asText())
                    .as("Task description should remain the same")
                    .isEqualTo(firstCompletedTask.get("description").asText());
            
            assertThat(secondCompletedTask.get("completed").asBoolean())
                    .as("Task should still be completed")
                    .isTrue()
                    .isEqualTo(firstCompletedTask.get("completed").asBoolean());
            
            assertThat(secondCompletedTask.get("createdAt").asText())
                    .as("Task createdAt should remain the same")
                    .isEqualTo(firstCompletedTask.get("createdAt").asText());
            
            // Complete the task a third time to further verify idempotency
            MvcResult thirdCompleteResult = mockMvc.perform(put("/api/tasks/" + taskId + "/complete"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String thirdCompleteResponseBody = thirdCompleteResult.getResponse().getContentAsString();
            JsonNode thirdCompletedTask = objectMapper.readTree(thirdCompleteResponseBody);
            
            // Verify third completion produces same result
            assertThat(thirdCompletedTask.get("completed").asBoolean())
                    .as("Task should still be completed after third PUT")
                    .isTrue();
            
            assertThat(thirdCompletedTask.get("description").asText())
                    .as("Task description should remain unchanged after third PUT")
                    .isEqualTo(description);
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
