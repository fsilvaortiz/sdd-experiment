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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static net.jqwik.api.Arbitraries.strings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for task creation using jqwik.
 * 
 * **Validates: Requirements 1.1, 1.2, 1.3, 1.4**
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskCreationPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 1: Creación válida de tareas
     * 
     * Para cualquier descripción válida (no nula, no vacía), cuando se crea una tarea,
     * el sistema debe retornar una tarea con:
     * (1) un ID único no nulo,
     * (2) la misma descripción proporcionada,
     * (3) estado completed=false,
     * (4) un timestamp createdAt válido, y
     * (5) código HTTP 201.
     */
    @Test
    void validTaskCreationHasCorrectProperties() throws Exception {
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
            
            // Record the time before creation
            LocalDateTime beforeCreation = LocalDateTime.now();
            
            // Create task via HTTP POST
            String requestBody = String.format("{\"description\":\"%s\"}", 
                    escapeJson(description));
            
            MvcResult mvcResult = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())  // (5) Verify HTTP 201
                    .andReturn();
            
            // Record the time after creation
            LocalDateTime afterCreation = LocalDateTime.now();
            
            // Parse response
            String responseBody = mvcResult.getResponse().getContentAsString();
            JsonNode taskResponse = objectMapper.readTree(responseBody);
            
            // (1) Verify ID is unique and not null
            assertThat(taskResponse.get("id").asLong())
                    .as("Task ID should not be null and should be positive")
                    .isPositive();
            
            // (2) Verify description matches the provided one
            assertThat(taskResponse.get("description").asText())
                    .as("Task description should match the provided description")
                    .isEqualTo(description);
            
            // (3) Verify completed status is false
            assertThat(taskResponse.get("completed").asBoolean())
                    .as("Task should not be completed initially")
                    .isFalse();
            
            // (4) Verify createdAt timestamp is valid
            String createdAtStr = taskResponse.get("createdAt").asText();
            LocalDateTime createdAt = LocalDateTime.parse(createdAtStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            
            assertThat(createdAt)
                    .as("CreatedAt timestamp should not be null")
                    .isNotNull()
                    .as("CreatedAt should be between before and after creation time")
                    .isBetween(beforeCreation.minusSeconds(1), afterCreation.plusSeconds(1));
        }
    }
    
    /**
     * Additional property test to verify ID uniqueness across multiple task creations.
     * This ensures that each task gets a truly unique identifier.
     */
    @Test
    void taskIdsAreUnique() throws Exception {
        // Define the property using jqwik's API
        Arbitrary<String> descriptions = strings()
                .alpha()
                .numeric()
                .withChars(' ', '-', '_')
                .ofMinLength(1)
                .ofMaxLength(255)
                .filter(s -> !s.isBlank());
        
        // Run the property test 50 times
        for (int i = 0; i < 50; i++) {
            String description1 = descriptions.sample();
            String description2 = descriptions.sample();
            
            // Create first task
            String requestBody1 = String.format("{\"description\":\"%s\"}", 
                    escapeJson(description1));
            MvcResult result1 = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody1))
                    .andExpect(status().isCreated())
                    .andReturn();
            
            // Create second task
            String requestBody2 = String.format("{\"description\":\"%s\"}", 
                    escapeJson(description2));
            MvcResult result2 = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody2))
                    .andExpect(status().isCreated())
                    .andReturn();
            
            // Parse responses
            JsonNode task1 = objectMapper.readTree(result1.getResponse().getContentAsString());
            JsonNode task2 = objectMapper.readTree(result2.getResponse().getContentAsString());
            
            long id1 = task1.get("id").asLong();
            long id2 = task2.get("id").asLong();
            
            // Verify IDs are different
            assertThat(id1)
                    .as("Task IDs should be unique")
                    .isNotEqualTo(id2);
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
