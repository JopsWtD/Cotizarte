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
public class AddressRequest {

    @NotBlank(message = "La dirección es obligatoria.")
    @Size(max = 200, message = "La dirección no puede superar 200 caracteres.")
    private String rawAddress;

    @Size(max = 50, message = "El alias no puede superar 50 caracteres.")
    private String alias;

    @Size(max = 1000, message = "El punto de referencia no puede superar 1000 caracteres.")
    private String landmark;
}
