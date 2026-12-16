package com.cotizarte.backend.application.usecases.productvariant;

import com.cotizarte.backend.application.port.in.productvariant.ICreateProductVariantUseCase;
import com.cotizarte.backend.application.port.out.ProductVariantRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.DuplicateResourceException;
import com.cotizarte.backend.domain.model.ProductVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProductVariantUseCaseImpl implements ICreateProductVariantUseCase {

    private final ProductVariantRepositoryPort productVariantRepositoryPort;
    private final ProductVariantValidator productVariantValidator;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public ProductVariant createProductVariant(Long bakeryId, Long productId, ProductVariant productVariant) {

        accessValidator.lockOwnedBakery(bakeryId);
        productVariantValidator.requireProductInBakery(bakeryId, productId);

        ProductVariant variantToSave = productVariant.toBuilder()
                .id(null)
                .productId(productId)
                .name(productVariant.getName().trim())
                .units(productVariant.getUnits() != null ? productVariant.getUnits() : 1)
                .active(true)
                .build();

        productVariantValidator.validate(bakeryId, variantToSave);

        if (productVariantRepositoryPort.existsByProductIdAndName(productId, variantToSave.getName())) {
            throw new DuplicateResourceException(
                    "Ya existe una variante con el nombre " + variantToSave.getName() + " para este producto.");
        }

        return productVariantRepositoryPort.save(variantToSave);
    }
}
