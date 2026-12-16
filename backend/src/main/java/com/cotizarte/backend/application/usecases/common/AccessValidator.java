package com.cotizarte.backend.application.usecases.common;

import com.cotizarte.backend.application.port.out.BakeryRepositoryPort;
import com.cotizarte.backend.application.port.out.CurrentUserPort;
import com.cotizarte.backend.domain.exception.BakeryNotFoundException;
import com.cotizarte.backend.domain.exception.CotizArteForbiddenException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.Bakery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Comprobaciones de rol y propiedad compartidas por los casos de uso de cuentas y catálogo.
 * El actor se obtiene siempre de CurrentUserPort (token JWT).
 */
@Component
@RequiredArgsConstructor
public class AccessValidator {

    private final CurrentUserPort currentUserPort;
    private final BakeryRepositoryPort bakeryRepositoryPort;

    public Actor requireCustomer() {
        Actor actor = currentUserPort.current();
        if (!actor.isCustomer()) {
            throw new CotizArteForbiddenException("Esta operación solo está disponible para clientes.");
        }
        return actor;
    }

    public Actor requireBakeryAdmin() {
        Actor actor = currentUserPort.current();
        if (!actor.isBakeryAdmin()) {
            throw new CotizArteForbiddenException("Esta operación solo está disponible para administradores de repostería.");
        }
        return actor;
    }

    /**
     * Verifica que el administrador autenticado sea dueño de la repostería y adquiere el bloqueo
     * PESSIMISTIC_WRITE sobre ella. Debe llamarse dentro de una transacción de escritura.
     */
    public Bakery lockOwnedBakery(Long bakeryId) {
        Actor actor = requireBakeryAdmin();
        Bakery bakery = bakeryRepositoryPort.findByIdForUpdate(bakeryId)
                .orElseThrow(() -> new BakeryNotFoundException("No existe una repostería con el ID: " + bakeryId));
        assertOwner(actor, bakery);
        return bakery;
    }

    /** Verifica propiedad sin bloqueo, para consultas administrativas. */
    public Bakery getOwnedBakery(Long bakeryId) {
        Actor actor = requireBakeryAdmin();
        Bakery bakery = bakeryRepositoryPort.findById(bakeryId)
                .orElseThrow(() -> new BakeryNotFoundException("No existe una repostería con el ID: " + bakeryId));
        assertOwner(actor, bakery);
        return bakery;
    }

    /** Repostería visible en el catálogo público (debe existir y estar activa). */
    public Bakery getActiveBakery(Long bakeryId) {
        return bakeryRepositoryPort.findById(bakeryId)
                .filter(Bakery::isActive)
                .orElseThrow(() -> new BakeryNotFoundException("No existe una repostería activa con el ID: " + bakeryId));
    }

    private void assertOwner(Actor actor, Bakery bakery) {
        if (!bakery.getAdminId().equals(actor.id())) {
            throw new CotizArteForbiddenException("No tienes permiso para administrar esta repostería.");
        }
    }
}
