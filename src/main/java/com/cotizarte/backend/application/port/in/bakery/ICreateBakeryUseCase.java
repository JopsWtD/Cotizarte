package com.cotizarte.backend.application.port.in.bakery;

import com.cotizarte.backend.domain.model.Bakery;

public interface ICreateBakeryUseCase {

    /** Crea la repostería asignándola al administrador autenticado. */
    Bakery createBakery(Bakery bakery);
}
