package com.cotizarte.backend.application.port.in.bakery;

import com.cotizarte.backend.domain.model.Bakery;

public interface IUpdateBakeryUseCase {
    Bakery updateBakery(Long id, Bakery bakery);
}
