package com.cotizarte.backend.application.usecases.productvariant;

import com.cotizarte.backend.application.port.in.productvariant.IChangeProductVariantStatusUseCase;
import com.cotizarte.backend.application.port.out.ProductVariantRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ProductVariantNotFoundException;
import com.cotizarte.backend.domain.exception.ResourceStatusConflictException;
import com.cotizarte.backend.domain.model.ProductVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChangeProductVariantStatusUseCaseImpl implements IChangeProductVariantStatusUseCase {

    private final ProductVariantRepositoryPort productVariantRepositoryPort;
    private final ProductVariantValidator productVariantValidator;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void activateProductVariant(Long bakeryId, Long productId, Long id) {
        changeStatus(bakeryId, productId, id, true);
    }

    @Override
    @Transactional
    public void deactivateProductVariant(Long bakeryId, Long productId, Long id) {
        changeStatus(bakeryId, productId, id, false);
    }

    private void changeStatus(Long bakeryId, Long productId, Long id, boolean active) {

        accessValidator.lockOwnedBakery(bakeryId);
        productVariantValidator.requireProductInBakery(bakeryId, productId);

        ProductVariant variant = productVariantRepositoryPort.findByIdAndProductId(id, productId)
                .orElseThrow(() -> new ProductVariantNotFoundException("No existe una variante con el ID: " + id));

        if (variant.isActive() == active) {
            throw new ResourceStatusConflictException(active
                    ? "Esta variante ya se encuentra activada."
                    : "Esta variante ya se encuentra desactivada.");
        }

        variant.setActive(active);
        productVariantRepositoryPort.save(variant);
    }
}
