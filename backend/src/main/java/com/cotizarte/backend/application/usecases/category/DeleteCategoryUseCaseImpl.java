package com.cotizarte.backend.application.usecases.category;

import com.cotizarte.backend.application.port.in.category.IDeleteCategoryUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.CategoryInUseException;
import com.cotizarte.backend.domain.exception.CategoryNotFoundException;
import com.cotizarte.backend.domain.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * categories no tiene columna de estado: la eliminación es física y solo se permite
 * si ningún producto usa la categoría.
 */
@Service
@RequiredArgsConstructor
public class DeleteCategoryUseCaseImpl implements IDeleteCategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;
    private final ProductRepositoryPort productRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void deleteCategory(Long bakeryId, Long id) {

        accessValidator.lockOwnedBakery(bakeryId);

        Category category = categoryRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new CategoryNotFoundException("No existe una categoría con el ID: " + id));

        if (productRepositoryPort.existsByCategoryId(id)) {
            throw new CategoryInUseException("No se puede eliminar la categoría porque tiene productos asociados.");
        }

        categoryRepositoryPort.delete(category);
    }
}
