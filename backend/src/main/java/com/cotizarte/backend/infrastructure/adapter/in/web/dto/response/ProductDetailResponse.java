package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Detalle público de un producto con sus variantes activas.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailResponse {

    private ProductResponse product;

    private List<ProductVariantResponse> variants;
}
