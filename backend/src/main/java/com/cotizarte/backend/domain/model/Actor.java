package com.cotizarte.backend.domain.model;

import com.cotizarte.backend.domain.enums.Role;

/**
 * Usuario autenticado que ejecuta una operación. Se obtiene siempre del token JWT
 * mediante CurrentUserPort, nunca de un ID recibido en el request.
 */
public record Actor(Long id, Role role) {

    public boolean isCustomer() {
        return role == Role.CUSTOMER;
    }

    public boolean isBakeryAdmin() {
        return role == Role.BAKERY_ADMIN;
    }
}
