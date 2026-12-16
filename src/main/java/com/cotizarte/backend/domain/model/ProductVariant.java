package com.cotizarte.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Presentación vendible de un producto. Regla del esquema (chk_productvariants_correct_weight):
 * si tiene sizeId, weight debe ser null; si no tiene sizeId, weight es obligatorio y mayor que cero.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariant {

    private Long id;

    private Long productId;

    private Long sizeId;

    private Long recipeId;

    private String name;

    private BigDecimal weight;

    private Integer units;

    private BigDecimal price;

    private boolean active;
}
