package com.cotizarte.backend.application.port.in.product;

public interface IChangeProductStatusUseCase {

    void activateProduct(Long bakeryId, Long id);

    void deactivateProduct(Long bakeryId, Long id);
}
