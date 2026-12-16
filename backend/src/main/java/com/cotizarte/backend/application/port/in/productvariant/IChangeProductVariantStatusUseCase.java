package com.cotizarte.backend.application.port.in.productvariant;

public interface IChangeProductVariantStatusUseCase {

    void activateProductVariant(Long bakeryId, Long productId, Long id);

    void deactivateProductVariant(Long bakeryId, Long productId, Long id);
}
