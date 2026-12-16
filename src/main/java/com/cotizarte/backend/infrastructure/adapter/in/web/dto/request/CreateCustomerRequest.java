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
public class CreateCustomerRequest {

    @NotBlank(message="El correo electrónico es obligatorio.")
    @Email(message="El correo electrónico no es válido.")
    @Size(max=150)
    private String email;

    @NotBlank(message="La contraseña es obligatoria.")
    @Size(min=8,max=72,message="La contraseña debe tener entre 8 y 72 caracteres.")
    private String password;

    @NotBlank(message="El primer nombre es obligatorio.")
    @Size(max=40)
    private String firstName;

    @Size(max=40)
    private String middleName;

    @NotBlank(message="El primer apellido es obligatorio.")
    @Size(max=40)
    private String surname;

    @Size(max=40)
    private String secondSurname;

    @NotBlank(message="El número de teléfono es obligatorio.")
    @Size(max=20)
    private String phone;
}
