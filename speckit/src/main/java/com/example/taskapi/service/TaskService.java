package com.example.taskapi.service;

import com.example.taskapi.dto.CreateTaskRequest;
import com.example.taskapi.model.Task;
import java.util.List;

public interface TaskService {

    Task createTask(CreateTaskRequest request);

    List<Task> getAllTasks();

    Task getTaskById(Long id);

    Task completeTask(Long id);

    void deleteTask(Long id);
}
