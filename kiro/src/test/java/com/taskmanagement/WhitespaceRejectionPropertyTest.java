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

/**
 * Property-based tests for whitespace-only description rejection using jqwik.
 * 
 * **Validates: Requirements 1.6**
 */
@SpringBootTest
@AutoConfigureMockMvc
class WhitespaceRejectionPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Feature: task-management-api, Property 2: Rechazo de descripciones con solo whitespace
     * 
     * Para cualquier string compuesto únicamente de caracteres de espacio en blanco
     * (espacios, tabs, newlines), intentar crear una tarea debe resultar en un error
     * con código HTTP 400.
     */
    @Test
    void whitespaceOnlyDescriptionsAreRejected() throws Exception {
        // Define arbitrary for whitespace-only strings
        Arbitrary<String> whitespaceStrings = Arbitraries.oneOf(
                // Spaces only
                strings().withCharRange(' ', ' ').ofMinLength(1).ofMaxLength(50),
                // Tabs only
                strings().withCharRange('\t', '\t').ofMinLength(1).ofMaxLength(50),
                // Newlines only
                strings().withCharRange('\n', '\n').ofMinLength(1).ofMaxLength(50),
                // Carriage returns only
                strings().withCharRange('\r', '\r').ofMinLength(1).ofMaxLength(50),
                // Mixed whitespace characters
                Arbitraries.strings()
                        .withChars(' ', '\t', '\n', '\r')
                        .ofMinLength(1)
                        .ofMaxLength(50)
        );
        
        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            String whitespaceDescription = whitespaceStrings.sample();
            
            // Attempt to create a task with whitespace-only description
            String requestBody = String.format("{\"description\":\"%s\"}", 
                    escapeJson(whitespaceDescription));
            
            MvcResult result = mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andReturn();
            
            // Verify HTTP 400 Bad Request
            int statusCode = result.getResponse().getStatus();
            assertThat(statusCode)
                    .as("Whitespace-only description should result in HTTP 400 Bad Request")
                    .isEqualTo(400);
            
            // Parse error response
            String responseBody = result.getResponse().getContentAsString();
            assertThat(responseBody)
                    .as("Error response body should not be empty")
                    .isNotEmpty();
            
            JsonNode errorResponse = objectMapper.readTree(responseBody);
            
            // Verify error message is present and descriptive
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
            
            // Verify timestamp is present
            assertThat(errorResponse.has("timestamp"))
                    .as("Error response should contain 'timestamp' field")
                    .isTrue();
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
