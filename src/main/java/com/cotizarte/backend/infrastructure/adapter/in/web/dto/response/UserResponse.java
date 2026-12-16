package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import com.cotizarte.backend.domain.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String email;

    private String firstName;

    private String middleName;

    private String surname;

    private String secondSurname;

    private String phone;

    private Role role;

    private boolean active;
}
