package com.example.managertask.security;
import com.example.managertask.model.User;
import org.junit.jupiter.api.*; import org.springframework.test.util.ReflectionTestUtils;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
 JwtService jwt; CustomUserDetails userDetails;
 @BeforeEach void setUp(){jwt=new JwtService();ReflectionTestUtils.setField(jwt,"secretKey","mySecretKeyForJWTTokenGenerationAndValidationPurposesOnly123456789012345678901234567890");ReflectionTestUtils.setField(jwt,"jwtExpiration",86400000L);User u=new User();u.setId(1L);u.setName("Ana");u.setEmail("ana@test.com");u.setPassword("encoded");userDetails=new CustomUserDetails(u);}
 @Test void generateToken_defaultExpiration(){String token=jwt.generateToken(userDetails);assertNotNull(token);assertEquals("ana@test.com",jwt.extractUsername(token));assertTrue(jwt.validateToken(token,userDetails));}
 @Test void generateToken_customExpiration(){String token=jwt.generateToken(userDetails,60000L);assertTrue(jwt.extractExpiration(token).after(new Date()));}
 @Test void extractUsername(){assertEquals("ana@test.com",jwt.extractUsername(jwt.generateToken(userDetails)));}
 @Test void extractExpiration(){assertNotNull(jwt.extractExpiration(jwt.generateToken(userDetails)));}
 @Test void extractClaim(){String token=jwt.generateToken(userDetails);assertEquals("ana@test.com",jwt.extractClaim(token,claims->claims.getSubject()));}
 @Test void validateToken_rejectsDifferentUser(){String token=jwt.generateToken(userDetails);User u=new User();u.setEmail("other@test.com");u.setPassword("encoded");assertFalse(jwt.validateToken(token,new CustomUserDetails(u)));}
}
