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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for persistence round-trip validation using jqwik.
 * 
 * **Validates: Requirements 6.1**
 */
@SpringBootTest
@AutoConfigureMockMvc
class PersistenceRoundTripPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 13: Round-trip de persistencia en creación
     * 
     * Para cualquier tarea creada, inmediatamente después de la creación,
     * recuperar esa tarea por su ID debe retornar una tarea con los mismos
     * valores en todos los campos.
     */
    @Test
    void persistenceRoundTripPreservesAllFields() throws Exception {
        // Define the property using jqwik's API
        Arbitrary<String> descriptions = strings()
                .alpha()
                .numeric()
                .withChars(' ', '-', '_', '.', ',', '!', '?')
                .ofMinLength(1)
                .ofMaxLength(255)
                .filter(s -> !s.isBlank());
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            String description = descriptions.sample();
            
            // Step 1: Create a task via HTTP POST
            String requestBody = String.format("{\"description\":\"%s\"}", 
                    escapeJson(description));
            
            MvcResult createResult = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andReturn();
            
            // Parse the creation response
            String createResponseBody = createResult.getResponse().getContentAsString();
            JsonNode createdTask = objectMapper.readTree(createResponseBody);
            
            // Extract all fields from the created task
            long createdId = createdTask.get("id").asLong();
            String createdDescription = createdTask.get("description").asText();
            boolean createdCompleted = createdTask.get("completed").asBoolean();
            String createdAt = createdTask.get("createdAt").asText();
            
            // Step 2: Retrieve the task by ID via HTTP GET
            MvcResult getResult = mockMvc.perform(get("/api/tasks/" + createdId))
                    .andExpect(status().isOk())
                    .andReturn();
            
            // Parse the retrieval response
            String getResponseBody = getResult.getResponse().getContentAsString();
            JsonNode retrievedTask = objectMapper.readTree(getResponseBody);
            
            // Step 3: Verify all fields match exactly (round-trip validation)
            assertThat(retrievedTask.get("id").asLong())
                    .as("Retrieved task ID should match created task ID")
                    .isEqualTo(createdId);
            
            assertThat(retrievedTask.get("description").asText())
                    .as("Retrieved task description should match created task description")
                    .isEqualTo(createdDescription)
                    .isEqualTo(description);
            
            assertThat(retrievedTask.get("completed").asBoolean())
                    .as("Retrieved task completed status should match created task completed status")
                    .isEqualTo(createdCompleted)
                    .isFalse();
            
            assertThat(retrievedTask.get("createdAt").asText())
                    .as("Retrieved task createdAt should match created task createdAt")
                    .isEqualTo(createdAt);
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
