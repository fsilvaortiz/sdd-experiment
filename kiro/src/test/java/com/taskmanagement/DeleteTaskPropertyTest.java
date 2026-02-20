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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for DELETE endpoint.
 * 
 * **Validates: Requirements 4.1, 4.2, 4.3, 4.4, 6.3**
 */
@SpringBootTest
@AutoConfigureMockMvc
class DeleteTaskPropertyTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Feature: task-management-api, Property 8: Eliminación remueve tarea del sistema
     * 
     * Para cualquier tarea existente, cuando se elimina con DELETE, intentar recuperarla
     * posteriormente (por GET con su ID o en la lista completa) debe indicar que la tarea
     * ya no existe.
     */
    @Test
    void deletedTaskIsRemovedFromSystem() throws Exception {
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
            
            // Delete the task
            mockMvc.perform(delete("/api/tasks/" + taskId))
                    .andExpect(status().isNoContent());
            
            // Verify task is not in the list
            MvcResult listResult = mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String listResponseBody = listResult.getResponse().getContentAsString();
            JsonNode taskList = objectMapper.readTree(listResponseBody);
            
            boolean taskFoundInList = false;
            for (JsonNode task : taskList) {
                if (task.get("id").asLong() == taskId) {
                    taskFoundInList = true;
                    break;
                }
            }
            
            assertThat(taskFoundInList)
                    .as("Deleted task should not appear in task list")
                    .isFalse();
            
            // Verify task cannot be retrieved by ID (should return 404)
            mockMvc.perform(get("/api/tasks/" + taskId))
                    .andExpect(status().isNotFound());
        }
    }
    
    /**
     * Feature: task-management-api, Property 9: DELETE exitoso retorna 204
     * 
     * Para cualquier tarea existente, cuando se elimina con DELETE, el sistema debe
     * retornar código HTTP 204 (No Content).
     */
    @Test
    void deleteSuccessReturns204() throws Exception {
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
            
            // Delete the task and verify HTTP 204
            MvcResult deleteResult = mockMvc.perform(delete("/api/tasks/" + taskId))
                    .andExpect(status().isNoContent())  // Verify HTTP 204
                    .andReturn();
            
            // Verify response body is empty (No Content)
            String deleteResponseBody = deleteResult.getResponse().getContentAsString();
            assertThat(deleteResponseBody)
                    .as("DELETE response body should be empty")
                    .isEmpty();
        }
    }

    /**
     * Feature: task-management-api, Property 10: ID inexistente en DELETE retorna 404
     *
     * Para cualquier ID que no corresponda a una tarea existente, intentar eliminar
     * esa tarea debe resultar en un error con código HTTP 404.
     */
    @Test
    void nonExistentIdInDeleteReturns404() throws Exception {
        // Define the property using jqwik's API - generate random IDs
        Arbitrary<Long> nonExistentIds = Arbitraries.longs()
                .between(1000000L, 9999999L);  // Use large IDs unlikely to exist

        // Run the property test 100 times
        for (int i = 0; i < 100; i++) {
            Long nonExistentId = nonExistentIds.sample();

            // Attempt to delete a task with non-existent ID
            mockMvc.perform(delete("/api/tasks/" + nonExistentId))
                    .andExpect(status().isNotFound());  // Verify HTTP 404
        }
    }

    /**
     * Feature: task-management-api, Property 15: Persistencia de eliminación
     *
     * Para cualquier tarea existente, después de eliminarla, intentar recuperarla
     * por su ID debe resultar en un error 404, confirmando que la eliminación fue
     * persistida.
     */
    @Test
    void deletionIsPersisted() throws Exception {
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

            // Delete the task
            mockMvc.perform(delete("/api/tasks/" + taskId))
                    .andExpect(status().isNoContent());

            // Verify deletion is persisted: attempting to retrieve by ID returns 404
            mockMvc.perform(get("/api/tasks/" + taskId))
                    .andExpect(status().isNotFound());

            // Also verify it's not in the list (additional persistence check)
            MvcResult listResult = mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andReturn();

            String listResponseBody = listResult.getResponse().getContentAsString();
            JsonNode taskList = objectMapper.readTree(listResponseBody);

            boolean taskFoundInList = false;
            for (JsonNode task : taskList) {
                if (task.get("id").asLong() == taskId) {
                    taskFoundInList = true;
                    break;
                }
            }

            assertThat(taskFoundInList)
                    .as("Deleted task should not appear in task list after deletion is persisted")
                    .isFalse();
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
