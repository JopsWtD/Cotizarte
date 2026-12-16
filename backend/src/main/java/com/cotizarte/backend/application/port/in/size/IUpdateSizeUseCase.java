package com.cotizarte.backend.application.port.in.size;

import com.cotizarte.backend.domain.model.Size;

public interface IUpdateSizeUseCase {
    Size updateSize(Long bakeryId, Long id, Size size);
}
