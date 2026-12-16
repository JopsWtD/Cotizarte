package com.cotizarte.backend.application.port.in.product;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveProductUseCase {

    /** Catálogo público: productos activos de una repostería activa. */
    Page<Product> searchPublic(Long bakeryId, ProductSearchCriteria criteria, Pageable pageable);

    /** Catálogo público: producto activo de una repostería activa. */
    Product getPublicProductById(Long id);

    /** Administración: requiere ser dueño de la repostería. */
    Page<Product> searchOwn(Long bakeryId, ProductSearchCriteria criteria, Pageable pageable);

    Product getOwnProductById(Long bakeryId, Long id);
}
