package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotNull(message = "La categoría es obligatoria.")
    @Positive(message = "El ID de la categoría no es válido.")
    private Long categoryId;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 60, message = "El nombre no puede superar 60 caracteres.")
    private String name;

    @Size(max = 300, message = "La descripción no puede superar 300 caracteres.")
    private String description;

    @Size(max = 500, message = "La URL de la imagen no puede superar 500 caracteres.")
    private String imageUrl;
}
