package com.cotizarte.backend.application.usecases.product;

import com.cotizarte.backend.application.port.in.product.ICreateProductUseCase;
import com.cotizarte.backend.application.port.out.CategoryRepositoryPort;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.CategoryNotFoundException;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProductUseCaseImpl implements ICreateProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final CategoryRepositoryPort categoryRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public Product createProduct(Long bakeryId, Product product) {

        accessValidator.lockOwnedBakery(bakeryId);

        categoryRepositoryPort.findByIdAndBakeryId(product.getCategoryId(), bakeryId)
                .orElseThrow(() -> new CategoryNotFoundException(
                        "No existe una categoría con el ID " + product.getCategoryId() + " en esta repostería."));

        String name = product.getName().trim();

        if (productRepositoryPort.existsByBakeryIdAndName(bakeryId, name)) {
            throw new DuplicateResourceException("Ya existe un producto con el nombre: " + name);
        }

        return productRepositoryPort.save(product.toBuilder()
                .id(null)
                .bakeryId(bakeryId)
                .name(name)
                .active(true)
                .build());
    }
}
