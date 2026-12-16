package com.cotizarte.backend.application.port.in.category;

import com.cotizarte.backend.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveCategoryUseCase {

    /** Catálogo público: categorías de una repostería activa. */
    Page<Category> getPublicCategories(Long bakeryId, Pageable pageable);

    /** Administración: requiere ser dueño de la repostería. */
    Page<Category> getOwnCategories(Long bakeryId, Pageable pageable);

    Category getOwnCategoryById(Long bakeryId, Long id);
}
