package com.example.managertask.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
        @NotBlank(message = "Project name is required")
        @Size(min = 2, max = 255, message = "Project name must be between 2 and 255 characters")
        String name,
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,
        @NotNull(message = "Creator ID is required")
        Long createdById
) {}
