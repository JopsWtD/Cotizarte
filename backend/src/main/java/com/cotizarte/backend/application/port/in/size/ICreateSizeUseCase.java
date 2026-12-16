package com.cotizarte.backend.application.port.in.size;

import com.cotizarte.backend.domain.model.Size;

public interface ICreateSizeUseCase {
    Size createSize(Long bakeryId, Size size);
}
