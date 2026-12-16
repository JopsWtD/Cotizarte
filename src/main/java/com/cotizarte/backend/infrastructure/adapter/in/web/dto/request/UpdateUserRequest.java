package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class UpdateUserRequest {

    @NotBlank
    @Email
    @Size(max=150)
    private String email;

    @NotBlank
    @Size(max=40)
    private String firstName;

    @Size(max=40)
    private String middleName;

    @NotBlank
    @Size(max=40)
    private String surname;

    @Size(max=40)
    private String secondSurname;

    @NotBlank
    @Size(max=20)
    private String phone;

}
