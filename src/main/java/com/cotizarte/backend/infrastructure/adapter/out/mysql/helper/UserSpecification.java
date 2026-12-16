package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.UserEntity;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<UserEntity> emailStartsWith(String email) {
        return (root, query, criteriaBuilder) ->
                (email == null || email.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), email.toLowerCase() + "%");
    }

    public static Specification<UserEntity> firstNameStartsWith(String firstName) {
        return (root, query, criteriaBuilder) ->
                (firstName == null || firstName.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), firstName.toLowerCase() + "%");
    }

    public static Specification<UserEntity> middleNameStartsWith(String middleName) {
        return (root, query, criteriaBuilder) ->
                (middleName == null || middleName.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get(middleName)), middleName.toLowerCase() + "%");
    }

    public static Specification<UserEntity> surnameStartsWith(String surname) {
        return (root, query, criteriaBuilder) ->
                (surname == null || surname.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("surname")), surname.toLowerCase() + "%");
    }

    public static Specification<UserEntity> secondSurnameStartsWith(String secondSurname) {
        return (root, query, criteriaBuilder) ->
                (secondSurname == null || secondSurname.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("secondSurname")), secondSurname.toLowerCase() + "%");
    }

    public static Specification<UserEntity> userRoleIs(Role role) {
        return (root, query, criteriaBuilder) ->
                role == null ? null
                        : criteriaBuilder.equal(root.get("role"), role);
    }

    public static Specification<UserEntity> isUserActive(Boolean active) {
        return (root, query, criteriaBuilder) ->
                active == null ? null
                        : criteriaBuilder.equal(root.get("active"), active);
    }

}
