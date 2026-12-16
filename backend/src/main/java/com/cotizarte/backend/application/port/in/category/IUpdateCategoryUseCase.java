package com.cotizarte.backend.application.port.in.category;

import com.cotizarte.backend.domain.model.Category;

public interface IUpdateCategoryUseCase {
    Category updateCategory(Long bakeryId, Long id, Category category);
}
