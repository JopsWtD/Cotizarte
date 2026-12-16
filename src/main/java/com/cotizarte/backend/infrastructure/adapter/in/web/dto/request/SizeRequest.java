package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SizeRequest {

    @NotBlank(message = "El nombre del tamaño es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
    private String name;

    @NotNull(message = "El peso es obligatorio.")
    @DecimalMin(value = "0.00", inclusive = false, message = "El peso debe ser mayor que cero.")
    @Digits(integer = 8, fraction = 2, message = "El peso admite hasta 8 enteros y 2 decimales.")
    private BigDecimal weight;
}
