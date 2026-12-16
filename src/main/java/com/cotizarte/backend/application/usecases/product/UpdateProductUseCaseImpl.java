package com.cotizarte.backend.application.usecases.product;

import com.cotizarte.backend.application.port.in.product.IUpdateProductUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.CategoryNotFoundException;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.exception.ProductNotFoundException;
import com.cotizarte.backend.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Modifica categoría, nombre, descripción e imagen. Conserva ID, repostería y estado.
 */
@Service
@RequiredArgsConstructor
public class UpdateProductUseCaseImpl implements IUpdateProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final CategoryRepositoryPort categoryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Product updateProduct(Long bakeryId, Long id, Product product) {

        accessValidator.lockOwnedBakery(bakeryId);

        Product existingProduct = productRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new ProductNotFoundException("No existe un producto con el ID: " + id));

        categoryRepositoryPort.findByIdAndBakeryId(product.getCategoryId(), bakeryId)
                .orElseThrow(() -> new CategoryNotFoundException(
                        "No existe una categoría con el ID " + product.getCategoryId() + " en esta repostería."));

        String name = product.getName().trim();

        if (productRepositoryPort.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id)) {
            throw new DuplicateResourceException("Ya existe un producto con el nombre: " + name);
        }

        existingProduct.setCategoryId(product.getCategoryId());
        existingProduct.setName(name);
        existingProduct.setDescription(product.getDescription());
        existingProduct.setImageUrl(product.getImageUrl());

        return productRepositoryPort.save(existingProduct);
    }
}
