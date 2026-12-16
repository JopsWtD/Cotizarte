package com.cotizarte.backend.application.usecases.category;

import com.cotizarte.backend.application.port.in.category.IRetrieveCategoryUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.CategoryNotFoundException;
import com.cotizarte.backend.domain.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveCategoryUseCaseImpl implements IRetrieveCategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    public Page<Category> getPublicCategories(Long bakeryId, Pageable pageable) {
        accessValidator.getActiveBakery(bakeryId);
        return categoryRepositoryPort.findByBakeryId(bakeryId, pageable);
    }

    @Override
    public Page<Category> getOwnCategories(Long bakeryId, Pageable pageable) {
        accessValidator.getOwnedBakery(bakeryId);
        return categoryRepositoryPort.findByBakeryId(bakeryId, pageable);
    }

    @Override
    public Category getOwnCategoryById(Long bakeryId, Long id) {
        accessValidator.getOwnedBakery(bakeryId);
        return categoryRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new CategoryNotFoundException("No existe una categoría con el ID: " + id));
    }
}
