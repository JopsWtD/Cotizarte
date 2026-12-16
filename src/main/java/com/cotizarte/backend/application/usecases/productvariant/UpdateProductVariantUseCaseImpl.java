package com.cotizarte.backend.application.usecases.productvariant;

import com.cotizarte.backend.application.port.in.productvariant.IUpdateProductVariantUseCase;
import com.cotizarte.backend.application.port.out.ProductVariantRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.exception.ProductVariantNotFoundException;
import com.cotizarte.backend.domain.model.ProductVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Modifica tamaño, receta, nombre, peso, unidades y precio. Conserva ID, producto y estado.
 * Los pedidos existentes conservan su precio y peso históricos en order_details.
 */
@Service
@RequiredArgsConstructor
public class UpdateProductVariantUseCaseImpl implements IUpdateProductVariantUseCase {

    private final ProductVariantRepositoryPort productVariantRepositoryPort;
    private final ProductVariantValidator productVariantValidator;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public ProductVariant updateProductVariant(Long bakeryId, Long productId, Long id, ProductVariant productVariant) {

        accessValidator.lockOwnedBakery(bakeryId);
        productVariantValidator.requireProductInBakery(bakeryId, productId);

        ProductVariant existingVariant = productVariantRepositoryPort.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new ProductVariantNotFoundException("No existe una variante con el ID: " + id));

        existingVariant.setSizeId(productVariant.getSizeId());
        existingVariant.setRecipeId(productVariant.getRecipeId());
        existingVariant.setName(productVariant.getName().trim());
        existingVariant.setWeight(productVariant.getWeight());
        existingVariant.setUnits(productVariant.getUnits() != null ? productVariant.getUnits() : 1);
        existingVariant.setPrice(productVariant.getPrice());

        productVariantValidator.validate(bakeryId, existingVariant);

        if (productVariantRepositoryPort.existsByProductIdAndNameAndIdNot(productId, existingVariant.getName(), id)) {
            throw new DuplicateResourceException(
                    "Ya existe una variante con el nombre " + existingVariant.getName() + " para este producto.");
        }

        return productVariantRepositoryPort.save(existingVariant);
    }
}
