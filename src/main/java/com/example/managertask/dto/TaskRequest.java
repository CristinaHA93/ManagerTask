package com.example.managertask.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
        String title,
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,
        @NotNull(message = "Project ID is required")
        Long projectId,
        Long assignedToId,
        @Size(min = 2, max = 50, message = "Status must be between 2 and 50 characters")
        String status
) {}
