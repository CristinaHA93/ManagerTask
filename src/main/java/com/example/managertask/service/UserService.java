package com.example.managertask.service;

import com.example.managertask.dto.UserRequest;
import com.example.managertask.dto.UserResponse;
import com.example.managertask.exception.UserNotFoundException;
import com.example.managertask.mapper.UserMapper;
import com.example.managertask.model.User;
import com.example.managertask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserRequest userRequest) {
        User user = userMapper.toEntity(userRequest);
        // validate password presence
        if (user.getPassword() == null || user.getPassword().trim().length() < 6) {
            throw new com.example.managertask.exception.InvalidArgumentException("Password must be at least 6 characters");
        }
        // encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public Page<UserResponse> getAllUsers(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());

        return userRepository.findAll(pageable)
                .map(userMapper::toResponse);
    }

    public Optional<UserResponse> getUserById(Long id) {
        log.info("Getting user with id: {}", id);
        return userRepository.findById(id)
                .map(userMapper::toResponse);
    }

    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User userToUpdate = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userMapper.updateEntity(userRequest, userToUpdate);
        // encode password if present
        if (userRequest.password() != null && userRequest.password().trim().length() > 0) {
            if (userRequest.password().trim().length() < 6) {
                throw new com.example.managertask.exception.InvalidArgumentException("Password must be at least 6 characters");
            }
            userToUpdate.setPassword(passwordEncoder.encode(userRequest.password()));
        }
        userToUpdate.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(userToUpdate);
        return userMapper.toResponse(savedUser);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    public UserResponse patchUser(Long id, UserRequest userRequest) {
        User userToUpdate = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userMapper.patchEntity(userRequest, userToUpdate);
        // encode password if provided
        if (userRequest.password() != null && userRequest.password().trim().length() > 0) {
            if (userRequest.password().trim().length() < 6) {
                throw new com.example.managertask.exception.InvalidArgumentException("Password must be at least 6 characters");
            }
            userToUpdate.setPassword(passwordEncoder.encode(userRequest.password()));
        }
        userToUpdate.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(userToUpdate);
        return userMapper.toResponse(savedUser);
    }

    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}