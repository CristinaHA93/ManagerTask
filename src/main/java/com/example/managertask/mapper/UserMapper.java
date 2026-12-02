package com.example.managertask.mapper;

import com.example.managertask.dto.UserRequest;
import com.example.managertask.dto.UserResponse;
import com.example.managertask.model.Role;
import com.example.managertask.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    

    public User toEntity(UserRequest userRequest) {
        User user = new User();
        user.setName(userRequest.name());
        user.setEmail(userRequest.email());
        user.setPassword(userRequest.password());
        user.setRoles(userRequest.roles());

        return user;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRoles(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public void updateEntity(UserRequest userRequest, User user) {
        user.setName(userRequest.name());
        user.setEmail(userRequest.email());
        if (userRequest.password() != null) {
            user.setPassword(userRequest.password());
        }
        if (userRequest.roles() != null) {
            user.setRoles(userRequest.roles());
        }
    }

    public void patchEntity(UserRequest userRequest, User user) {
        if (userRequest.name() != null) {
            user.setName(userRequest.name());
        }
        if (userRequest.email() != null) {
            user.setEmail(userRequest.email());
        }
        if (userRequest.password() != null) {
            user.setPassword(userRequest.password());
        }
        if (userRequest.roles() != null) {
            user.setRoles(userRequest.roles());
        }
    }
}
