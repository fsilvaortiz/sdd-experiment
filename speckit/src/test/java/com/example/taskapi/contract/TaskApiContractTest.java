package com.example.taskapi.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskapi.model.Task;
import com.example.taskapi.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
@DisplayName("OpenAPI Contract Compliance Tests")
class TaskApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Nested
    @DisplayName("POST /api/v1/tasks")
    class CreateTaskContract {

        @Test
        @DisplayName("returns 201 with application/json content type")
        void contentType() throws Exception {
            mockMvc.perform(post("/api/v1/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\": \"Test\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        @DisplayName("response contains all required fields per OpenAPI schema")
        void responseSchema() throws Exception {
            mockMvc.perform(post("/api/v1/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\": \"Test\", \"description\": \"Desc\"}"))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.title").isString())
                    .andExpect(jsonPath("$.description").isString())
                    .andExpect(jsonPath("$.completed").isBoolean())
                    .andExpect(jsonPath("$.createdAt").isString());
        }

        @Test
        @DisplayName("400 error response matches ErrorResponse schema")
        void errorSchema() throws Exception {
            mockMvc.perform(post("/api/v1/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\": \"no title\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errorCode").isString())
                    .andExpect(jsonPath("$.message").isString())
                    .andExpect(jsonPath("$.correlationId").isString());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/tasks")
    class ListTasksContract {

        @Test
        @DisplayName("returns 200 with application/json array")
        void contentType() throws Exception {
            mockMvc.perform(get("/api/v1/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/tasks/{id}")
    class GetTaskContract {

        @Test
        @DisplayName("returns 200 with TaskResponse schema")
        void responseSchema() throws Exception {
            Task task = createTask("Test");

            mockMvc.perform(get("/api/v1/tasks/" + task.getId()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.title").isString())
                    .andExpect(jsonPath("$.completed").isBoolean())
                    .andExpect(jsonPath("$.createdAt").isString());
        }

        @Test
        @DisplayName("404 matches ErrorResponse schema")
        void notFoundSchema() throws Exception {
            mockMvc.perform(get("/api/v1/tasks/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"))
                    .andExpect(jsonPath("$.message").isString())
                    .andExpect(jsonPath("$.correlationId").isString());
        }
    }

    @Nested
    @DisplayName("PATCH /api/v1/tasks/{id}/complete")
    class CompleteTaskContract {

        @Test
        @DisplayName("returns 200 with TaskResponse schema")
        void responseSchema() throws Exception {
            Task task = createTask("Test");

            mockMvc.perform(patch("/api/v1/tasks/" + task.getId() + "/complete"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.completed").value(true));
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/tasks/{id}")
    class DeleteTaskContract {

        @Test
        @DisplayName("returns 204 with no content")
        void noContent() throws Exception {
            Task task = createTask("Test");

            mockMvc.perform(delete("/api/v1/tasks/" + task.getId()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("404 matches ErrorResponse schema")
        void notFoundSchema() throws Exception {
            mockMvc.perform(delete("/api/v1/tasks/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
        }
    }

    private Task createTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        return taskRepository.save(task);
    }
}
