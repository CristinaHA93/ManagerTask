package com.example.managertask.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.example.managertask.model.Role;
import java.time.LocalDateTime;
import java.util.Set;

public record LoginResponse(
        Long id,
        String name,
        String email,
        Set<Role> roles,
        String token,
        String message,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime loginTime
) {}
