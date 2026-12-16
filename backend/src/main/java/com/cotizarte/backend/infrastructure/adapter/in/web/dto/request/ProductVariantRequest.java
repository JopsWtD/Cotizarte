package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Indique sizeId (sin weight) o weight (sin sizeId). units es opcional y por defecto vale 1.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantRequest {

    @Positive(message = "El ID del tamaño no es válido.")
    private Long sizeId;

    @NotNull(message = "La receta es obligatoria.")
    @Positive(message = "El ID de la receta no es válido.")
    private Long recipeId;

    @NotBlank(message = "El nombre de la variante es obligatorio.")
    @Size(max = 70, message = "El nombre no puede superar 70 caracteres.")
    private String name;

    @DecimalMin(value = "0.00", inclusive = false, message = "El peso debe ser mayor que cero.")
    @Digits(integer = 8, fraction = 2, message = "El peso admite hasta 8 enteros y 2 decimales.")
    private BigDecimal weight;

    @Positive(message = "Las unidades deben ser mayores que cero.")
    private Integer units;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo.")
    @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 10 enteros y 2 decimales.")
    private BigDecimal price;
}
