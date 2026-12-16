package com.cotizarte.backend.application.port.in.category;

public interface IDeleteCategoryUseCase {
    void deleteCategory(Long bakeryId, Long id);
}
