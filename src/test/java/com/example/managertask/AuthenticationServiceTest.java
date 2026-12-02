package com.example.managertask.service;
import com.example.managertask.dto.*; import com.example.managertask.exception.*;
import com.example.managertask.model.User; import com.example.managertask.repository.UserRepository;
import com.example.managertask.security.JwtService;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
 @Mock UserRepository repo; @Mock PasswordEncoder encoder; @Mock JwtService jwt; AuthenticationService service;
 @BeforeEach void setUp(){service=new AuthenticationService(repo,encoder,jwt);}
 @Test void login_valid(){User u=new User();u.setId(1L);u.setName("Ana");u.setEmail("ana@test.com");u.setPassword("encoded");u.setRoles(Set.of());LoginRequest r=new LoginRequest("ana@test.com","secret1");when(repo.findByEmail("ana@test.com")).thenReturn(Optional.of(u));when(encoder.matches("secret1","encoded")).thenReturn(true);when(jwt.generateToken(any())).thenReturn("jwt-token");LoginResponse x=service.login(r);assertEquals("jwt-token",x.token());assertEquals(1L,x.id());}
 @Test void login_missing(){LoginRequest r=new LoginRequest("missing@test.com","secret1");when(repo.findByEmail("missing@test.com")).thenReturn(Optional.empty());assertThrows(UserNotFoundException.class,()->service.login(r));}
 @Test void login_invalidPassword(){User u=new User();u.setPassword("encoded");LoginRequest r=new LoginRequest("ana@test.com","wrong");when(repo.findByEmail("ana@test.com")).thenReturn(Optional.of(u));when(encoder.matches("wrong","encoded")).thenReturn(false);assertThrows(InvalidArgumentException.class,()->service.login(r));}
}
