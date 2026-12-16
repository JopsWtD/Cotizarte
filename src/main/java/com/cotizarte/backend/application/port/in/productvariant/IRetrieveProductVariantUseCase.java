package com.cotizarte.backend.application.port.in.productvariant;

import com.cotizarte.backend.domain.model.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IRetrieveProductVariantUseCase {

    /** Catálogo público: variantes activas de un producto activo de una repostería activa. */
    List<ProductVariant> getPublicVariants(Long productId);

    Page<ProductVariant> getOwnVariants(Long bakeryId, Long productId, Boolean active, Pageable pageable);

    ProductVariant getOwnVariantById(Long bakeryId, Long productId, Long id);
}
