package com.example.managertask;

import com.example.managertask.model.Project;
import com.example.managertask.model.Role;
import com.example.managertask.model.Task;
import com.example.managertask.model.User;
import com.example.managertask.repository.ProjectRepository;
import com.example.managertask.repository.TaskRepository;
import com.example.managertask.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Testcontainers
class PostgreSqlContainerTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("managertask_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.docker.compose.enabled", () -> "false");
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void postgresContainer_persistsAndLoadsUser() {
        User user = new User();
        user.setName("Ana");
        user.setEmail("ana.container@test.com");
        user.setPassword("encoded-password");
        user.setRoles(Set.of(Role.USER));

        User saved = userRepository.saveAndFlush(user);

        assertNotNull(saved.getId());
        assertEquals("ana.container@test.com", userRepository.findById(saved.getId()).orElseThrow().getEmail());
    }

    @Test
    void postgresContainer_persistsProjectAndTaskRelations() {
        User creator = new User();
        creator.setName("Cristina");
        creator.setEmail("cristina.container@test.com");
        creator.setPassword("encoded-password");
        creator.setRoles(Set.of(Role.MANAGER));
        creator = userRepository.saveAndFlush(creator);

        Project project = new Project();
        project.setName("Container project");
        project.setDescription("Integration through PostgreSQL Testcontainers");
        project.setCreatedBy(creator);
        project = projectRepository.saveAndFlush(project);

        Task task = new Task();
        task.setTitle("Container task");
        task.setDescription("Persisted in the real PostgreSQL container");
        task.setStatus("PENDING");
        task.setProject(project);
        task.setAssignedTo(creator);
        task.setUser(creator);
        task = taskRepository.saveAndFlush(task);

        Task loaded = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals(project.getId(), loaded.getProject().getId());
        assertEquals(creator.getId(), loaded.getAssignedTo().getId());
    }
}
