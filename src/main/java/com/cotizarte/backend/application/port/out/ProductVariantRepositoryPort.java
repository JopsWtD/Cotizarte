package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepositoryPort {

    ProductVariant save(ProductVariant productVariant);

    Optional<ProductVariant> findById(Long id);

    Optional<ProductVariant> findByIdAndProductId(Long id, Long productId);

    /** active == null devuelve todas las variantes del producto. */
    Page<ProductVariant> findByProductId(Long productId, Boolean active, Pageable pageable);

    List<ProductVariant> findActiveByProductId(Long productId);

    boolean existsByProductIdAndName(Long productId, String name);

    boolean existsByProductIdAndNameAndIdNot(Long productId, String name, Long id);
}
