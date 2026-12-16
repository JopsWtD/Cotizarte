package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Actor;

public interface CurrentUserPort {

    /**
     * Devuelve el usuario autenticado y activo.
     *
     * @throws com.cotizarte.backend.domain.exception.CotizArteUnauthorizedException si no hay sesión válida
     *         o la cuenta está desactivada.
     */
    Actor current();

}
