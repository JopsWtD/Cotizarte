package com.cotizarte.backend.application.port.in.productvariant;

import com.cotizarte.backend.domain.model.ProductVariant;

public interface IUpdateProductVariantUseCase {
    ProductVariant updateProductVariant(Long bakeryId, Long productId, Long id, ProductVariant productVariant);
}
