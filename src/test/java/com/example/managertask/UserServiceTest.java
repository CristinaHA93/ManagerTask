package com.example.managertask.service;
import com.example.managertask.dto.UserRequest; import com.example.managertask.dto.UserResponse;
import com.example.managertask.exception.InvalidArgumentException; import com.example.managertask.exception.UserNotFoundException;
import com.example.managertask.mapper.UserMapper; import com.example.managertask.model.User;
import com.example.managertask.repository.UserRepository;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*; import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
 @Mock UserRepository repo; @Mock UserMapper mapper; @Mock PasswordEncoder encoder; UserService service;
 @BeforeEach void setUp(){service=new UserService(repo,mapper,encoder);}

 @Test void createUser_encodesPasswordAndSaves(){UserRequest r=new UserRequest("Ana","ana@test.com","secret1",Set.of());User u=new User();u.setPassword("secret1");User saved=new User();saved.setId(1L);UserResponse x=new UserResponse(1L,"Ana","ana@test.com",Set.of(),null,null);when(mapper.toEntity(r)).thenReturn(u);when(encoder.encode("secret1")).thenReturn("encoded");when(repo.save(u)).thenReturn(saved);when(mapper.toResponse(saved)).thenReturn(x);assertEquals(x,service.createUser(r));assertEquals("encoded",u.getPassword());}
 @Test void createUser_rejectsShortPassword(){UserRequest r=new UserRequest("Ana","ana@test.com","123",Set.of());User u=new User();u.setPassword("123");when(mapper.toEntity(r)).thenReturn(u);assertThrows(InvalidArgumentException.class,()->service.createUser(r));verify(repo,never()).save(any());}
 @Test void getAllUsers_mapsPage(){User u=new User();u.setId(1L);UserResponse x=new UserResponse(1L,"Ana","ana@test.com",Set.of(),null,null);when(repo.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(u)));when(mapper.toResponse(u)).thenReturn(x);Page<UserResponse> p=service.getAllUsers(0,10,"name");assertEquals(1,p.getTotalElements());}
 @Test void getUserById_found(){User u=new User();u.setId(1L);UserResponse x=new UserResponse(1L,"Ana","ana@test.com",Set.of(),null,null);when(repo.findById(1L)).thenReturn(Optional.of(u));when(mapper.toResponse(u)).thenReturn(x);assertEquals(x,service.getUserById(1L).orElseThrow());}
 @Test void getUserById_empty(){when(repo.findById(99L)).thenReturn(Optional.empty());assertTrue(service.getUserById(99L).isEmpty());}
 @Test void updateUser_updatesAndEncodes(){User u=new User();u.setId(1L);UserRequest r=new UserRequest("Ana","ana@test.com","newpass",Set.of());UserResponse x=new UserResponse(1L,"Ana","ana@test.com",Set.of(),null,null);when(repo.findById(1L)).thenReturn(Optional.of(u));when(encoder.encode("newpass")).thenReturn("encoded");when(repo.save(u)).thenReturn(u);when(mapper.toResponse(u)).thenReturn(x);assertEquals(x,service.updateUser(1L,r));assertEquals("encoded",u.getPassword());}
 @Test void updateUser_missing(){UserRequest r=new UserRequest("Ana","ana@test.com",null,Set.of());when(repo.findById(99L)).thenReturn(Optional.empty());assertThrows(UserNotFoundException.class,()->service.updateUser(99L,r));}
 @Test void deleteUser_existing(){when(repo.existsById(1L)).thenReturn(true);service.deleteUser(1L);verify(repo).deleteById(1L);}
 @Test void deleteUser_missing(){when(repo.existsById(99L)).thenReturn(false);assertThrows(UserNotFoundException.class,()->service.deleteUser(99L));}
 @Test void patchUser_patches(){User u=new User();u.setId(1L);UserRequest r=new UserRequest(null,null,null,null);UserResponse x=new UserResponse(1L,"Ana","ana@test.com",Set.of(),null,null);when(repo.findById(1L)).thenReturn(Optional.of(u));when(repo.save(u)).thenReturn(u);when(mapper.toResponse(u)).thenReturn(x);assertEquals(x,service.patchUser(1L,r));verify(mapper).patchEntity(r,u);}
 @Test void getUserEntityById_returnsEntity(){User u=new User();u.setId(1L);when(repo.findById(1L)).thenReturn(Optional.of(u));assertSame(u,service.getUserEntityById(1L));}
}
