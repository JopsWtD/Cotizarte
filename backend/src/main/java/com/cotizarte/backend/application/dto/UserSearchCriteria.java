package com.cotizarte.backend.application.dto;

import com.cotizarte.backend.domain.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchCriteria {

    private String email;

    private String firstName;

    private String middleName;

    private String surname;

    private String secondSurname;

    private String phone;

    private Role role;

    private Boolean active;
}
