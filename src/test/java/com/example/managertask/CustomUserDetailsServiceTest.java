package com.example.managertask;
import com.example.managertask.model.*; import com.example.managertask.repository.UserRepository;
import com.example.managertask.security.CustomUserDetails;
import com.example.managertask.security.CustomUserDetailsService;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
 @Mock UserRepository repo; CustomUserDetailsService service;
 @BeforeEach void setUp(){service=new CustomUserDetailsService(repo);}
 @Test void loadUserByUsername_found(){User u=new User();u.setId(1L);u.setName("Ana");u.setEmail("ana@test.com");u.setPassword("encoded");u.setRoles(Set.of(Role.USER));when(repo.findByEmail("ana@test.com")).thenReturn(Optional.of(u));
     CustomUserDetails d=(CustomUserDetails)service.loadUserByUsername("ana@test.com");assertEquals("ana@test.com",d.getUsername());assertEquals(1L,d.getId());assertEquals("ROLE_USER",d.getAuthorities().iterator().next().getAuthority());}
 @Test void loadUserByUsername_missing(){when(repo.findByEmail("missing@test.com")).thenReturn(Optional.empty());assertThrows(UsernameNotFoundException.class,()->service.loadUserByUsername("missing@test.com"));}
}
