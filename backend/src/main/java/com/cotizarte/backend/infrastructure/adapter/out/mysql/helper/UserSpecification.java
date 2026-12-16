package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.UserEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public final class UserSpecification {

    private UserSpecification() {
    }

    public static Specification<UserEntity> fromCriteria(UserSearchCriteria criteria) {
        return Specification.allOf(List.of(
                emailStartsWith(criteria.getEmail()),
                firstNameStartsWith(criteria.getFirstName()),
                middleNameStartsWith(criteria.getMiddleName()),
                surnameStartsWith(criteria.getSurname()),
                secondSurnameStartsWith(criteria.getSecondSurname()),
                phoneStartsWith(criteria.getPhone()),
                userRoleIs(criteria.getRole()),
                isUserActive(criteria.getActive())
        ));
    }

    public static Specification<UserEntity> emailStartsWith(String email) {
        return startsWith("email", email);
    }

    public static Specification<UserEntity> firstNameStartsWith(String firstName) {
        return startsWith("firstName", firstName);
    }

    public static Specification<UserEntity> middleNameStartsWith(String middleName) {
        return startsWith("middleName", middleName);
    }

    public static Specification<UserEntity> surnameStartsWith(String surname) {
        return startsWith("surname", surname);
    }

    public static Specification<UserEntity> secondSurnameStartsWith(String secondSurname) {
        return startsWith("secondSurname", secondSurname);
    }

    public static Specification<UserEntity> phoneStartsWith(String phone) {
        return startsWith("phone", phone);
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

    private static Specification<UserEntity> startsWith(String attribute, String value) {
        return (root, query, criteriaBuilder) ->
                (value == null || value.isBlank()) ? null
                        : criteriaBuilder.like(
                                criteriaBuilder.lower(root.get(attribute)),
                                value.trim().toLowerCase() + "%"
                        );
    }
}
