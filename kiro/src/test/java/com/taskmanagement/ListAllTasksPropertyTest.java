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

import java.util.HashSet;
import java.util.Set;

import static net.jqwik.api.Arbitraries.integers;
import static net.jqwik.api.Arbitraries.strings;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Property-based tests for listing all tasks using jqwik.
 * 
 * **Validates: Requirements 2.1**
 */
@SpringBootTest
@AutoConfigureMockMvc
class ListAllTasksPropertyTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TaskRepository taskRepository;
    
    /**
     * Feature: task-management-api, Property 3: Listar retorna todas las tareas
     * 
     * Para cualquier conjunto de tareas creadas en el sistema, una solicitud GET
     * debe retornar exactamente todas esas tareas con código HTTP 200, sin omitir
     * ni duplicar ninguna.
     */
    @Test
    void listReturnsAllCreatedTasksWithoutOmissionsOrDuplicates() throws Exception {
        // Define arbitrary for number of tasks to create (0 to 20)
        Arbitrary<Integer> taskCounts = integers().between(0, 20);
        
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
            Set<Long> createdTaskIds = new HashSet<>();
            
            // Step 1: Create a random number of tasks
            for (int i = 0; i < taskCount; i++) {
                String description = descriptions.sample();
                String requestBody = String.format("{\"description\":\"%s\"}", 
                        escapeJson(description));
                
                MvcResult createResult = mockMvc.perform(post("/api/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                        .andExpect(status().isCreated())
                        .andReturn();
                
                // Extract the ID of the created task
                String createResponseBody = createResult.getResponse().getContentAsString();
                JsonNode createdTask = objectMapper.readTree(createResponseBody);
                long taskId = createdTask.get("id").asLong();
                createdTaskIds.add(taskId);
            }
            
            // Step 2: Retrieve all tasks via GET /api/tasks
            MvcResult getResult = mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            // Parse the response
            String getResponseBody = getResult.getResponse().getContentAsString();
            JsonNode tasksArray = objectMapper.readTree(getResponseBody);
            
            // Step 3: Verify the response is an array
            assertThat(tasksArray.isArray())
                    .as("GET /api/tasks should return a JSON array")
                    .isTrue();
            
            // Step 4: Extract IDs from the returned tasks
            Set<Long> returnedTaskIds = new HashSet<>();
            for (JsonNode taskNode : tasksArray) {
                long taskId = taskNode.get("id").asLong();
                
                // Check for duplicates
                assertThat(returnedTaskIds.contains(taskId))
                        .as("Task ID %d should not be duplicated in the response", taskId)
                        .isFalse();
                
                returnedTaskIds.add(taskId);
            }
            
            // Step 5: Verify all created tasks are returned (no omissions)
            assertThat(returnedTaskIds)
                    .as("GET /api/tasks should return all created tasks without omissions")
                    .containsAll(createdTaskIds);
            
            // Step 6: Verify no extra tasks are returned (exact match)
            assertThat(returnedTaskIds)
                    .as("GET /api/tasks should return exactly the created tasks (no extras)")
                    .isEqualTo(createdTaskIds);
            
            // Step 7: Verify the count matches exactly
            assertThat(tasksArray.size())
                    .as("Number of tasks in response should match number of created tasks")
                    .isEqualTo(taskCount);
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
