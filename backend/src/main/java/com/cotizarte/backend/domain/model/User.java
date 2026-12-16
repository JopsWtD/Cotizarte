package com.cotizarte.backend.domain.model;

import com.cotizarte.backend.domain.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;

    private String email;

    private String password;

    private String firstName;

    private String middleName;

    private String surname;

    private String secondSurname;

    private String phone;

    private Role role;

    private boolean active;
}
