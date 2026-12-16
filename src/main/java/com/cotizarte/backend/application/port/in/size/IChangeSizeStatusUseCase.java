package com.cotizarte.backend.application.port.in.size;

public interface IChangeSizeStatusUseCase {

    void activateSize(Long bakeryId, Long id);

    void deactivateSize(Long bakeryId, Long id);
}
