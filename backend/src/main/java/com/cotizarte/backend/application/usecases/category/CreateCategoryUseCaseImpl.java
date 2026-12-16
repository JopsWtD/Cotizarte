package com.cotizarte.backend.application.usecases.category;

import com.cotizarte.backend.application.port.in.category.ICreateCategoryUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCategoryUseCaseImpl implements ICreateCategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Category createCategory(Long bakeryId, Category category) {

        accessValidator.lockOwnedBakery(bakeryId);

        String name = category.getName().trim();

        if (categoryRepositoryPort.existsByBakeryIdAndName(bakeryId, name)) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + name);
        }

        return categoryRepositoryPort.save(Category.builder().bakeryId(bakeryId).name(name).build());
    }
}
