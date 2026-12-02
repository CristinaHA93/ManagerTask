package com.example.managertask;

import com.example.managertask.controller.*;
import com.example.managertask.dto.*;
import com.example.managertask.model.Role;
import com.example.managertask.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ControllerIntegrationTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc userMvc, projectMvc, taskMvc, authMvc;
    private UserService userService;
    private ProjectService projectService;
    private TaskService taskService;
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        projectService = Mockito.mock(ProjectService.class);
        taskService = Mockito.mock(TaskService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        userMvc = MockMvcBuilders.standaloneSetup(new UserController(userService)).build();
        projectMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService)).build();
        taskMvc = MockMvcBuilders.standaloneSetup(new TaskController(taskService)).build();
        authMvc = MockMvcBuilders.standaloneSetup(new AuthenticationController(authenticationService)).build();
    }

    @Test
    void userEndpoint_createsAndReadsUser() throws Exception {
        UserResponse response = new UserResponse(1L, "Ana", "ana@test.com", Set.of(Role.USER), null, null);
        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        userMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserRequest("Ana", "ana@test.com", "secret1", Set.of(Role.USER)))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@test.com"));

        when(userService.getUserById(1L)).thenReturn(Optional.of(response));
        userMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana"));
    }

    @Test
    void projectEndpoint_createsAndListsProjects() throws Exception {
        ProjectResponse response = new ProjectResponse(1L, "Demo", "Desc", 1L, "Ana", null, null);
        when(projectService.createProject(any(ProjectRequest.class))).thenReturn(response);
        when(projectService.getAllProjects()).thenReturn(List.of(response));

        projectMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProjectRequest("Demo", "Desc", 1L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Demo"));

        projectMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void taskEndpoint_createsAndDeletesTask() throws Exception {
        TaskResponse response = new TaskResponse(1L, "Implement", "Desc", "PENDING", 1L, "Demo", null, null, null, null);
        when(taskService.createTask(any(TaskRequest.class))).thenReturn(response);

        taskMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest("Implement", "Desc", 1L, null, "PENDING"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Implement"));

        taskMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void authenticationEndpoint_acceptsLoginRequest() throws Exception {
        LoginResponse response = new LoginResponse(1L, "Ana", "ana@test.com", Set.of(Role.USER), "token", "Login successful", null);
        when(authenticationService.login(any(LoginRequest.class))).thenReturn(response);

        authMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("ana@test.com", "secret1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.message").value("Login successful"));
    }
}
