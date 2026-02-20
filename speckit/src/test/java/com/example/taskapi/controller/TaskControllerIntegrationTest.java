package com.example.taskapi.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskapi.model.Task;
import com.example.taskapi.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    // --- US1: POST /api/v1/tasks ---

    @Test
    void createTask_withTitleAndDescription_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Comprar leche\", \"description\": \"En el supermercado\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Comprar leche")))
                .andExpect(jsonPath("$.description", is("En el supermercado")))
                .andExpect(jsonPath("$.completed", is(false)))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void createTask_withTitleOnly_returns201WithNullDescription() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Estudiar\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Estudiar")))
                .andExpect(jsonPath("$.description").doesNotExist());
    }

    @Test
    void createTask_withoutTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Sin título\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.correlationId", notNullValue()));
    }

    @Test
    void createTask_withBlankTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_ERROR")));
    }

    @Test
    void createTask_withTitleTooLong_returns400() throws Exception {
        String longTitle = "a".repeat(256);
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"" + longTitle + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("VALIDATION_ERROR")));
    }

    @Test
    void createTask_withUnknownFields_returns201IgnoringExtras() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Test\", \"unknownField\": \"ignored\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Test")));
    }

    // --- US1: GET /api/v1/tasks ---

    @Test
    void listTasks_withTasks_returns200WithArray() throws Exception {
        createSampleTask("Task 1");
        createSampleTask("Task 2");

        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Task 1")))
                .andExpect(jsonPath("$[1].title", is("Task 2")));
    }

    @Test
    void listTasks_empty_returns200WithEmptyArray() throws Exception {
        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // --- US2: GET /api/v1/tasks/{id} ---

    @Test
    void getTask_existingId_returns200() throws Exception {
        Task task = createSampleTask("Test Task");

        mockMvc.perform(get("/api/v1/tasks/" + task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(task.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Test Task")));
    }

    @Test
    void getTask_nonExistentId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("TASK_NOT_FOUND")))
                .andExpect(jsonPath("$.message", is("Task not found with id: 999")))
                .andExpect(jsonPath("$.correlationId", notNullValue()));
    }

    @Test
    void getTask_invalidIdFormat_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("INVALID_PARAMETER")));
    }

    // --- US2: PATCH /api/v1/tasks/{id}/complete ---

    @Test
    void completeTask_incompleteTask_returns200WithCompletedTrue() throws Exception {
        Task task = createSampleTask("Test Task");

        mockMvc.perform(patch("/api/v1/tasks/" + task.getId() + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.title", is("Test Task")));
    }

    @Test
    void completeTask_alreadyCompleted_returns200Idempotent() throws Exception {
        Task task = createSampleTask("Test Task");
        task.setCompleted(true);
        taskRepository.save(task);

        mockMvc.perform(patch("/api/v1/tasks/" + task.getId() + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)));
    }

    @Test
    void completeTask_nonExistentId_returns404() throws Exception {
        mockMvc.perform(patch("/api/v1/tasks/999/complete"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("TASK_NOT_FOUND")));
    }

    // --- US3: DELETE /api/v1/tasks/{id} ---

    @Test
    void deleteTask_existingId_returns204() throws Exception {
        Task task = createSampleTask("Test Task");

        mockMvc.perform(delete("/api/v1/tasks/" + task.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteTask_thenGetSameId_returns404() throws Exception {
        Task task = createSampleTask("Test Task");

        mockMvc.perform(delete("/api/v1/tasks/" + task.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tasks/" + task.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTask_nonExistentId_returns404() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode", is("TASK_NOT_FOUND")));
    }

    @Test
    void deleteTask_invalidIdFormat_returns400() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode", is("INVALID_PARAMETER")));
    }

    // --- Helper ---

    private Task createSampleTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        return taskRepository.save(task);
    }
}
