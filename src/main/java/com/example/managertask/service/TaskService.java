package com.example.managertask.service;

import com.example.managertask.dto.TaskRequest;
import com.example.managertask.dto.TaskResponse;
import com.example.managertask.exception.InvalidArgumentException;
import com.example.managertask.exception.ProjectNotFoundException;
import com.example.managertask.exception.TaskNotFoundException;
import com.example.managertask.mapper.TaskMapper;
import com.example.managertask.model.Project;
import com.example.managertask.model.Task;
import com.example.managertask.model.User;
import com.example.managertask.repository.ProjectRepository;
import com.example.managertask.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final TaskMapper taskMapper;
    private final UserService userService;

    public TaskResponse createTask(TaskRequest taskRequest) {
        if (taskRequest.title() == null || taskRequest.title().trim().isEmpty()) {
            throw new InvalidArgumentException("Task title is required");
        }
        Project project = projectRepository.findById(taskRequest.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(taskRequest.projectId()));
        
        Task task = taskMapper.toEntity(taskRequest);
        task.setProject(project);
        if (taskRequest.assignedToId() != null) {
            User assignedTo = userService.getUserEntityById(taskRequest.assignedToId());
            task.setAssignedTo(assignedTo);
        }
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponse(savedTask);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }

    public Optional<TaskResponse> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toResponse);
    }

    public TaskResponse updateTask(Long id, TaskRequest taskRequest) {
        if (taskRequest.title() == null || taskRequest.title().trim().isEmpty()) {
            throw new InvalidArgumentException("Task title is required");
        }
        Task taskToUpdate = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskMapper.updateEntity(taskRequest, taskToUpdate);
        if (taskRequest.assignedToId() != null) {
            User assignedTo = userService.getUserEntityById(taskRequest.assignedToId());
            taskToUpdate.setAssignedTo(assignedTo);
        }
        taskToUpdate.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(taskToUpdate);
        return taskMapper.toResponse(savedTask);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    public TaskResponse patchTask(Long id, TaskRequest taskRequest) {
        Task taskToUpdate = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskMapper.patchEntity(taskRequest, taskToUpdate);
        if (taskRequest.assignedToId() != null) {
            User assignedTo = userService.getUserEntityById(taskRequest.assignedToId());
            taskToUpdate.setAssignedTo(assignedTo);
        }
        taskToUpdate.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(taskToUpdate);
        return taskMapper.toResponse(savedTask);
    }
}
