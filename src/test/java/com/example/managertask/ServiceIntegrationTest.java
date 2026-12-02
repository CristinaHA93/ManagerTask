package com.example.managertask;

import com.example.managertask.dto.*;
import com.example.managertask.model.*;
import com.example.managertask.repository.*;
import com.example.managertask.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:integrationdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.docker.compose.enabled=false"
})
class ServiceIntegrationTest {
    @Autowired private UserService userService;
    @Autowired private ProjectService projectService;
    @Autowired private TaskService taskService;
    @Autowired private AuthenticationService authenticationService;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private TaskRepository taskRepository;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void userService_persistsAndRetrievesUser() {
        UserResponse created = userService.createUser(new UserRequest("Ana", "ana@test.com", "secret1", Set.of(Role.USER)));

        assertNotNull(created.id());
        assertEquals("ana@test.com", created.email());
        assertEquals(1, userService.getAllUsers(0, 10, "id").getTotalElements());
        assertTrue(userService.getUserById(created.id()).isPresent());
    }

    @Test
    void projectService_persistsProjectForCreator() {
        UserResponse creator = userService.createUser(new UserRequest("Ana", "ana@test.com", "secret1", Set.of(Role.USER)));
        ProjectResponse created = projectService.createProject(new ProjectRequest("Demo", "Desc", creator.id()));

        assertNotNull(created.id());
        assertEquals("Demo", created.name());
        assertEquals(1, projectService.getAllProjects().size());
    }

    @Test
    void taskService_persistsAndListsTask() {
        User creator = new User(); creator.setName("Ana"); creator.setEmail("ana@test.com"); creator.setPassword("encoded"); creator.setRoles(Set.of(Role.USER));
        creator = userRepository.save(creator);

        Project project = new Project(); project.setName("Demo"); project.setDescription("Desc"); project.setCreatedBy(creator); project = projectRepository.save(project);
        Task task = new Task(); task.setTitle("Implement"); task.setDescription("Desc"); task.setStatus("PENDING"); task.setProject(project); task.setUser(creator); taskRepository.save(task);

        assertEquals(1, taskService.getAllTasks().size());
        assertTrue(taskService.getTaskById(task.getId()).isPresent());
    }

    @Test
    void authenticationService_loginsPersistedUser() {
        userService.createUser(new UserRequest("Ana", "ana@test.com", "secret1", Set.of(Role.USER)));

        LoginResponse response = authenticationService.login(new LoginRequest("ana@test.com", "secret1"));

        assertNotNull(response.token());
        assertEquals("ana@test.com", response.email());
        assertEquals("Login successful", response.message());
    }
}
