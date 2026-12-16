package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.User;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.UserEntity;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserEntity toEntity(User user) {

        if (user == null) return null;

        return UserEntity.builder().id(user.getId()).email(user.getEmail()).password(user.getPassword())
                .firstName(user.getFirstName()).middleName(user.getMiddleName()).surname(user.getSurname())
                .secondSurname(user.getSecondSurname()).phone(user.getPhone()).role(user.getRole())
                .active(user.isActive()).build();
    }

    public static User toModel(UserEntity userEntity) {

        if (userEntity == null) return null;

        return User.builder().id(userEntity.getId()).email(userEntity.getEmail()).password(userEntity.getPassword())
                .firstName(userEntity.getFirstName()).middleName(userEntity.getMiddleName()).surname(userEntity.getSurname())
                .secondSurname(userEntity.getSecondSurname()).phone(userEntity.getPhone()).role(userEntity.getRole())
                .active(userEntity.isActive()).build();
    }
}
