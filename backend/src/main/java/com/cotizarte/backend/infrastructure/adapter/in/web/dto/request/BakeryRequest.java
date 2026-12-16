package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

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
public class BakeryRequest {

    @NotBlank(message = "El nombre de la repostería es obligatorio.")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
    private String name;

    @Size(max = 255, message = "La URL del logo no puede superar 255 caracteres.")
    private String logo;

    @Size(max = 200, message = "La dirección no puede superar 200 caracteres.")
    private String address;

    @NotBlank(message = "El teléfono es obligatorio.")
    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres.")
    private String phone;

    @Size(max = 5000, message = "La descripción no puede superar 5000 caracteres.")
    private String description;
}
