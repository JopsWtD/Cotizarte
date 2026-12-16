package com.cotizarte.backend.application.port.in.category;

import com.cotizarte.backend.domain.model.Category;

public interface ICreateCategoryUseCase {
    Category createCategory(Long bakeryId, Category category);
}
