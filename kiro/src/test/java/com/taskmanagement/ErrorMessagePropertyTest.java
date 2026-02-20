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

import static net.jqwik.api.Arbitraries.longs;
import static net.jqwik.api.Arbitraries.strings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for descriptive error messages using jqwik.
 * 
 * **Validates: Requirements 5.1**
 */
@SpringBootTest
@AutoConfigureMockMvc
class ErrorMessagePropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 11: Errores contienen mensajes descriptivos
     * 
     * Para cualquier operación que resulte en un error (4xx o 5xx), la respuesta debe
     * incluir un mensaje de error no vacío que describa el problema.
     */
    @Test
    void errorResponsesContainDescriptiveMessages() throws Exception {
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            // Test various error scenarios
            
            // Scenario 1: POST with null description (400 Bad Request)
            testErrorScenario(
                    mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}")),
                    400,
                    "null description error"
            );
            
            // Scenario 2: POST with empty description (400 Bad Request)
            testErrorScenario(
                    mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"\"}")),
                    400,
                    "empty description error"
            );
            
            // Scenario 3: POST with blank description (400 Bad Request)
            testErrorScenario(
                    mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"   \"}")),
                    400,
                    "blank description error"
            );
            
            // Scenario 4: POST with invalid JSON (400 Bad Request)
            testErrorScenario(
                    mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{invalid json")),
                    400,
                    "invalid JSON error"
            );
            
            // Scenario 5: GET with non-existent ID (404 Not Found)
            // Generate random non-existent IDs
            long nonExistentId = 999999L + i;
            testErrorScenario(
                    mockMvc.perform(get("/api/tasks/" + nonExistentId)),
                    404,
                    "non-existent task error"
            );
        }
    }
    
    /**
     * Property test with generated invalid descriptions to test validation errors.
     */
    @Test
    void validationErrorsContainDescriptiveMessages() throws Exception {
        // Define arbitraries for invalid descriptions
        Arbitrary<String> blankStrings = strings()
                .withCharRange(' ', ' ')
                .ofMinLength(1)
                .ofMaxLength(50);
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            String blankDescription = blankStrings.sample();
            
            String requestBody = String.format("{\"description\":\"%s\"}", blankDescription);
            
            MvcResult result = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andReturn();
            
            // Should return 400 Bad Request
            int statusCode = result.getResponse().getStatus();
            assertThat(statusCode)
                    .as("Blank description should result in 400 Bad Request")
                    .isEqualTo(400);
            
            // Parse error response
            String responseBody = result.getResponse().getContentAsString();
            JsonNode errorResponse = objectMapper.readTree(responseBody);
            
            // Verify error message is present and not empty
            assertThat(errorResponse.has("message"))
                    .as("Error response should contain 'message' field")
                    .isTrue();
            
            String errorMessage = errorResponse.get("message").asText();
            assertThat(errorMessage)
                    .as("Error message should not be null or empty")
                    .isNotNull()
                    .isNotBlank();
            
            // Verify status field matches HTTP status
            assertThat(errorResponse.get("status").asInt())
                    .as("Error response status field should match HTTP status code")
                    .isEqualTo(400);
        }
    }
    
    /**
     * Property test with generated non-existent IDs to test 404 errors.
     */
    @Test
    void notFoundErrorsContainDescriptiveMessages() throws Exception {
        // Define arbitrary for non-existent IDs (large positive numbers)
        Arbitrary<Long> nonExistentIds = longs()
                .between(1000000L, 9999999L);
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            Long nonExistentId = nonExistentIds.sample();
            
            MvcResult result = mockMvc.perform(get("/api/tasks/" + nonExistentId))
                    .andReturn();
            
            // Should return 404 Not Found
            int statusCode = result.getResponse().getStatus();
            assertThat(statusCode)
                    .as("Non-existent task ID should result in 404 Not Found")
                    .isEqualTo(404);
            
            // Parse error response
            String responseBody = result.getResponse().getContentAsString();
            JsonNode errorResponse = objectMapper.readTree(responseBody);
            
            // Verify error message is present and not empty
            assertThat(errorResponse.has("message"))
                    .as("Error response should contain 'message' field")
                    .isTrue();
            
            String errorMessage = errorResponse.get("message").asText();
            assertThat(errorMessage)
                    .as("Error message should not be null or empty")
                    .isNotNull()
                    .isNotBlank()
                    .as("Error message should be descriptive")
                    .contains("not found", "Task");
            
            // Verify status field matches HTTP status
            assertThat(errorResponse.get("status").asInt())
                    .as("Error response status field should match HTTP status code")
                    .isEqualTo(404);
        }
    }
    
    /**
     * Helper method to test an error scenario and verify the error response.
     */
    private void testErrorScenario(
            org.springframework.test.web.servlet.ResultActions resultActions,
            int expectedStatus,
            String scenarioDescription
    ) throws Exception {
        MvcResult result = resultActions.andReturn();
        
        int statusCode = result.getResponse().getStatus();
        assertThat(statusCode)
                .as("Status code for " + scenarioDescription)
                .isEqualTo(expectedStatus);
        
        // Parse error response
        String responseBody = result.getResponse().getContentAsString();
        
        // For 404 with no body, skip message validation
        if (responseBody.isEmpty()) {
            return;
        }
        
        JsonNode errorResponse = objectMapper.readTree(responseBody);
        
        // Verify error message is present and not empty
        assertThat(errorResponse.has("message"))
                .as("Error response should contain 'message' field for " + scenarioDescription)
                .isTrue();
        
        String errorMessage = errorResponse.get("message").asText();
        assertThat(errorMessage)
                .as("Error message should not be null or empty for " + scenarioDescription)
                .isNotNull()
                .isNotBlank();
        
        // Verify status field matches HTTP status
        assertThat(errorResponse.has("status"))
                .as("Error response should contain 'status' field for " + scenarioDescription)
                .isTrue();
        
        assertThat(errorResponse.get("status").asInt())
                .as("Error response status field should match HTTP status code for " + scenarioDescription)
                .isEqualTo(expectedStatus);
        
        // Verify timestamp is present
        assertThat(errorResponse.has("timestamp"))
                .as("Error response should contain 'timestamp' field for " + scenarioDescription)
                .isTrue();
    }
}
