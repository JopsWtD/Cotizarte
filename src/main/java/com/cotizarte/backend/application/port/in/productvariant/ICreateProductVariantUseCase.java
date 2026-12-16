package com.cotizarte.backend.application.port.in.productvariant;

import com.cotizarte.backend.domain.model.ProductVariant;

public interface ICreateProductVariantUseCase {
    ProductVariant createProductVariant(Long bakeryId, Long productId, ProductVariant productVariant);
}
