package com.example.managertask.service;

import com.example.managertask.dto.LoginRequest;
import com.example.managertask.dto.LoginResponse;
import com.example.managertask.exception.InvalidArgumentException;
import com.example.managertask.exception.UserNotFoundException;
import com.example.managertask.model.User;
import com.example.managertask.repository.UserRepository;
import com.example.managertask.security.CustomUserDetails;
import com.example.managertask.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + loginRequest.email()));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new InvalidArgumentException("Invalid email or password");
        }

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRoles(),
                token,
                "Login successful",
                LocalDateTime.now()
        );
    }
}

