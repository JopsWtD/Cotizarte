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

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El correo electrónico no es válido.")
    @Size(max = 150, message = "El correo electrónico no puede superar 150 caracteres.")
    private String email;

    @NotBlank(message = "El primer nombre es obligatorio.")
    @Size(max = 40, message = "El primer nombre no puede superar 40 caracteres.")
    private String firstName;

    @Size(max = 40, message = "El segundo nombre no puede superar 40 caracteres.")
    private String middleName;

    @NotBlank(message = "El primer apellido es obligatorio.")
    @Size(max = 40, message = "El primer apellido no puede superar 40 caracteres.")
    private String surname;

    @Size(max = 40, message = "El segundo apellido no puede superar 40 caracteres.")
    private String secondSurname;

    @NotBlank(message = "El número de teléfono es obligatorio.")
    @Size(max = 20, message = "El número de teléfono no puede superar 20 caracteres.")
    private String phone;

}
