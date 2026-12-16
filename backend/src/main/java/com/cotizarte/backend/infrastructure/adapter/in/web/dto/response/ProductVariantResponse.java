package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantResponse {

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
