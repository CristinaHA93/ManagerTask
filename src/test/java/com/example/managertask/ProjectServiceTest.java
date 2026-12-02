package com.example.managertask.service;
import com.example.managertask.dto.*; import com.example.managertask.exception.*;
import com.example.managertask.mapper.ProjectMapper; import com.example.managertask.model.*;
import com.example.managertask.repository.ProjectRepository;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
 @Mock ProjectRepository repo; @Mock ProjectMapper mapper; @Mock UserService users; ProjectService service;
 @BeforeEach void setUp(){service=new ProjectService(repo,mapper,users);}
 private ProjectResponse response(Project p){return new ProjectResponse(p.getId(),p.getName(),p.getDescription(),1L,"Ana",null,null);}
 @Test void createProject_setsCreatorAndSaves(){ProjectRequest r=new ProjectRequest("Demo","Desc",1L);User creator=new User();creator.setId(1L);creator.setName("Ana");Project p=new Project();p.setName("Demo");Project saved=new Project();saved.setId(2L);saved.setName("Demo");saved.setCreatedBy(creator);ProjectResponse x=response(saved);when(users.getUserEntityById(1L)).thenReturn(creator);when(mapper.toEntity(r)).thenReturn(p);when(repo.save(p)).thenReturn(saved);when(mapper.toResponse(saved)).thenReturn(x);assertEquals(x,service.createProject(r));assertSame(creator,p.getCreatedBy());assertNotNull(p.getCreatedAt());}
 @Test void createProject_rejectsBlankName(){assertThrows(InvalidArgumentException.class,()->service.createProject(new ProjectRequest("  ",null,1L)));verifyNoInteractions(repo);}
 @Test void getAllProjects_mapsList(){Project p=new Project();p.setId(1L);p.setName("Demo");ProjectResponse x=response(p);when(repo.findAll()).thenReturn(List.of(p));when(mapper.toResponse(p)).thenReturn(x);assertEquals(List.of(x),service.getAllProjects());}
 @Test void getProjectById_found(){Project p=new Project();p.setId(1L);ProjectResponse x=response(p);when(repo.findById(1L)).thenReturn(Optional.of(p));when(mapper.toResponse(p)).thenReturn(x);assertEquals(x,service.getProjectById(1L).orElseThrow());}
 @Test void getProjectById_empty(){when(repo.findById(99L)).thenReturn(Optional.empty());assertTrue(service.getProjectById(99L).isEmpty());}
 @Test void updateProject_updatesAndSaves(){ProjectRequest r=new ProjectRequest("Updated","Desc",1L);Project p=new Project();p.setId(1L);ProjectResponse x=response(p);when(repo.findById(1L)).thenReturn(Optional.of(p));when(repo.save(p)).thenReturn(p);when(mapper.toResponse(p)).thenReturn(x);assertEquals(x,service.updateProject(1L,r));verify(mapper).updateEntity(r,p);}
 @Test void updateProject_missing(){when(repo.findById(99L)).thenReturn(Optional.empty());assertThrows(ProjectNotFoundException.class,()->service.updateProject(99L,new ProjectRequest("Demo",null,1L)));}
 @Test void deleteProject_existing(){when(repo.existsById(1L)).thenReturn(true);service.deleteProject(1L);verify(repo).deleteById(1L);}
 @Test void deleteProject_missing(){when(repo.existsById(99L)).thenReturn(false);assertThrows(ProjectNotFoundException.class,()->service.deleteProject(99L));}
 @Test void patchProject_patchesAndSaves(){Project p=new Project();p.setId(1L);ProjectRequest r=new ProjectRequest(null,"New desc",null);ProjectResponse x=response(p);when(repo.findById(1L)).thenReturn(Optional.of(p));when(repo.save(p)).thenReturn(p);when(mapper.toResponse(p)).thenReturn(x);assertEquals(x,service.patchProject(1L,r));verify(mapper).patchEntity(r,p);}
 @Test void getProjectEntityById_returnsEntity(){Project p=new Project();p.setId(1L);when(repo.findById(1L)).thenReturn(Optional.of(p));assertSame(p,service.getProjectEntityById(1L));}
}
