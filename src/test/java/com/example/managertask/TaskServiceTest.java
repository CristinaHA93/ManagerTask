package com.example.managertask.service;
import com.example.managertask.dto.*; import com.example.managertask.exception.*;
import com.example.managertask.mapper.TaskMapper; import com.example.managertask.model.*;
import com.example.managertask.repository.*;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
 @Mock TaskRepository taskRepo; @Mock ProjectRepository projectRepo; @Mock TaskMapper mapper; @Mock UserService users; TaskService service;
 @BeforeEach void setUp(){service=new TaskService(taskRepo,projectRepo,mapper,users);}
 private TaskResponse response(Task t){return new TaskResponse(t.getId(),t.getTitle(),t.getDescription(),t.getStatus(),1L,"Demo",null,null,null,null);}
 @Test void createTask_setsRelationsAndSaves(){TaskRequest r=new TaskRequest("Implement","Desc",1L,2L,"PENDING");Project project=new Project();project.setId(1L);project.setName("Demo");User assignee=new User();assignee.setId(2L);assignee.setName("Ana");Task t=new Task();t.setTitle("Implement");Task saved=new Task();saved.setId(3L);saved.setTitle("Implement");saved.setStatus("PENDING");saved.setProject(project);saved.setAssignedTo(assignee);TaskResponse x=response(saved);when(projectRepo.findById(1L)).thenReturn(Optional.of(project));when(users.getUserEntityById(2L)).thenReturn(assignee);when(mapper.toEntity(r)).thenReturn(t);when(taskRepo.save(t)).thenReturn(saved);when(mapper.toResponse(saved)).thenReturn(x);assertEquals(x,service.createTask(r));assertSame(project,t.getProject());assertSame(assignee,t.getAssignedTo());}
 @Test void createTask_rejectsBlankTitle(){assertThrows(InvalidArgumentException.class,()->service.createTask(new TaskRequest(" ",null,1L,null,null)));verifyNoInteractions(projectRepo);}
 @Test void createTask_missingProject(){when(projectRepo.findById(99L)).thenReturn(Optional.empty());assertThrows(ProjectNotFoundException.class,()->service.createTask(new TaskRequest("Task",null,99L,null,null)));}
 @Test void getAllTasks_mapsList(){Task t=new Task();t.setId(1L);t.setTitle("Task");TaskResponse x=response(t);when(taskRepo.findAll()).thenReturn(List.of(t));when(mapper.toResponse(t)).thenReturn(x);assertEquals(List.of(x),service.getAllTasks());}
 @Test void getTaskById_found(){Task t=new Task();t.setId(1L);TaskResponse x=response(t);when(taskRepo.findById(1L)).thenReturn(Optional.of(t));when(mapper.toResponse(t)).thenReturn(x);assertEquals(x,service.getTaskById(1L).orElseThrow());}
 @Test void getTaskById_empty(){when(taskRepo.findById(99L)).thenReturn(Optional.empty());assertTrue(service.getTaskById(99L).isEmpty());}
 @Test void updateTask_updatesAndSaves(){Task t=new Task();t.setId(1L);TaskRequest r=new TaskRequest("Updated",null,1L,null,"DONE");TaskResponse x=response(t);when(taskRepo.findById(1L)).thenReturn(Optional.of(t));when(taskRepo.save(t)).thenReturn(t);when(mapper.toResponse(t)).thenReturn(x);assertEquals(x,service.updateTask(1L,r));verify(mapper).updateEntity(r,t);}
 @Test void updateTask_missing(){when(taskRepo.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.updateTask(99L,new TaskRequest("Task",null,1L,null,null)));}
 @Test void deleteTask_existing(){when(taskRepo.existsById(1L)).thenReturn(true);service.deleteTask(1L);verify(taskRepo).deleteById(1L);}
 @Test void deleteTask_missing(){when(taskRepo.existsById(99L)).thenReturn(false);assertThrows(TaskNotFoundException.class,()->service.deleteTask(99L));}
 @Test void patchTask_patchesAndSaves(){Task t=new Task();t.setId(1L);TaskRequest r=new TaskRequest(null,null,null,null,"DONE");TaskResponse x=response(t);when(taskRepo.findById(1L)).thenReturn(Optional.of(t));when(taskRepo.save(t)).thenReturn(t);when(mapper.toResponse(t)).thenReturn(x);assertEquals(x,service.patchTask(1L,r));verify(mapper).patchEntity(r,t);}
}
