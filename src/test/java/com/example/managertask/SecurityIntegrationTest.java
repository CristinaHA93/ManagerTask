package com.example.managertask;

import com.example.managertask.model.Role;
import com.example.managertask.model.User;
import com.example.managertask.repository.UserRepository;
import com.example.managertask.security.CustomUserDetails;
import com.example.managertask.security.CustomUserDetailsService;
import com.example.managertask.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:securitydb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.docker.compose.enabled=false"
})
class SecurityIntegrationTest {
    @Autowired private JwtService jwtService;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() { userRepository.deleteAll(); }

    @Test
    void jwtService_generatesAndValidatesToken() {
        User user = savedUser("ana@test.com", "Ana");
        CustomUserDetails details = new CustomUserDetails(user);

        String token = jwtService.generateToken(details);

        assertEquals("ana@test.com", jwtService.extractUsername(token));
        assertTrue(jwtService.validateToken(token, details));
    }

    @Test
    void customUserDetailsService_loadsPersistedUser() {
        savedUser("ana@test.com", "Ana");

        CustomUserDetails details = (CustomUserDetails) userDetailsService.loadUserByUsername("ana@test.com");

        assertEquals("ana@test.com", details.getUsername());
        assertEquals("ROLE_USER", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void jwtService_rejectsTokenForDifferentUser() {
        User first = savedUser("ana@test.com", "Ana");
        User second = savedUser("other@test.com", "Other");
        String token = jwtService.generateToken(new CustomUserDetails(first));

        assertFalse(jwtService.validateToken(token, new CustomUserDetails(second)));
    }

    @Test
    void jwtService_supportsCustomExpiration() {
        User user = savedUser("ana@test.com", "Ana");

        String token = jwtService.generateToken(new CustomUserDetails(user), 60000L);

        assertNotNull(jwtService.extractExpiration(token));
        assertEquals("ana@test.com", jwtService.extractClaim(token, claims -> claims.getSubject()));
    }

    private User savedUser(String email, String name) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword("encoded");
        user.setRoles(Set.of(Role.USER));
        return userRepository.save(user);
    }
}
