package com.cotizarte.backend.application.usecases.product;

import com.cotizarte.backend.application.port.in.product.IChangeProductStatusUseCase;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.application.usecases.common.AccessValidator;
import com.cotizarte.backend.domain.exception.ProductNotFoundException;
import com.cotizarte.backend.domain.exception.ResourceStatusConflictException;
import com.cotizarte.backend.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChangeProductStatusUseCaseImpl implements IChangeProductStatusUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final AccessValidator accessValidator;

    @Override
    @Transactional
    public void activateProduct(Long bakeryId, Long id) {
        changeStatus(bakeryId, id, true);
    }

    @Override
    @Transactional
    public void deactivateProduct(Long bakeryId, Long id) {
        changeStatus(bakeryId, id, false);
    }

    private void changeStatus(Long bakeryId, Long id, boolean active) {

        accessValidator.lockOwnedBakery(bakeryId);

        Product product = productRepositoryPort.findByIdAndBakeryId(id, bakeryId)
                .orElseThrow(() -> new ProductNotFoundException("No existe un producto con el ID: " + id));

        if (product.isActive() == active) {
            throw new ResourceStatusConflictException(active
                    ? "Este producto ya se encuentra activado."
                    : "Este producto ya se encuentra desactivado.");
        }

        product.setActive(active);
        productRepositoryPort.save(product);
    }
}
