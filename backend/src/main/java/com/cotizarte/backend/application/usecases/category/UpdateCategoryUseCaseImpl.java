package com.cotizarte.backend.application.usecases.category;

import com.cotizarte.backend.application.port.in.category.IUpdateCategoryUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.CategoryNotFoundException;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCategoryUseCaseImpl implements IUpdateCategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Category updateCategory(Long bakeryId, Long id, Category category) {

        accessValidator.lockOwnedBakery(bakeryId);

        Category existingCategory = categoryRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new CategoryNotFoundException("No existe una categoría con el ID: " + id));

        String name = category.getName().trim();

        if (categoryRepositoryPort.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id)) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + name);
        }

        existingCategory.setName(name);
        return categoryRepositoryPort.save(existingCategory);
    }
}
