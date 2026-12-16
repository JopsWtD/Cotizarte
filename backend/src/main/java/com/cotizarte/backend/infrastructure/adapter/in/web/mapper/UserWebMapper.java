package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.User;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.RegisterUserRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.UpdateUserRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserWebMapper {

    public User toDomain(RegisterUserRequest request) {
        return User.builder().email(request.getEmail()).password(request.getPassword())
                .firstName(request.getFirstName()).middleName(request.getMiddleName())
                .surname(request.getSurname()).secondSurname(request.getSecondSurname())
                .phone(request.getPhone()).build();
    }

    public User toDomain(UpdateUserRequest request) {
        return User.builder().email(request.getEmail()).firstName(request.getFirstName()).middleName(request.getMiddleName())
                .surname(request.getSurname()).secondSurname(request.getSecondSurname()).phone(request.getPhone()).build();
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder().id(user.getId()).email(user.getEmail()).firstName(user.getFirstName())
                .middleName(user.getMiddleName()).surname(user.getSurname()).secondSurname(user.getSecondSurname())
                .phone(user.getPhone()).role(user.getRole()).active(user.isActive()).build();
    }
}
