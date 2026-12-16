package com.cotizarte.backend.application.services;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.port.out.*;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class OperationsAccessService {
    private final CurrentUserPort currentUserPort;
    private final BakeryRepositoryPort bakeryRepositoryPort;
    public Actor actor() { return currentUserPort.current(); }
    public void self(Long id) {
        if (!Objects.equals(actor().id(), id)) throw new CotizArteForbiddenException("No tienes acceso a esta cuenta.");
    }
    public void customer(Long id) {
        self(id);
        if (actor().role() != Role.CUSTOMER) throw new CotizArteForbiddenException("Se requiere una cuenta de cliente.");
    }
    public Long adminId() {
        Actor actor = actor();
        if (actor.role() != Role.BAKERY_ADMIN) throw new CotizArteForbiddenException("Se requiere una cuenta de administrador de repostería.");
        return actor.id();
    }
    public Bakery bakery(Long id) {
        return bakeryRepositoryPort.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Repostería no encontrada."));
    }
    public boolean owns(Bakery bakery) { return actor().role() == Role.BAKERY_ADMIN && Objects.equals(actor().id(), bakery.getAdminId()); }
    public Bakery readBakery(Long id) {
        Bakery b = bakery(id);
        if (!b.isActive() && !owns(b)) throw new CotizArteNotFoundException("Repostería no disponible.");
        return b;
    }
    public Bakery owner(Long id) {
        Bakery b = bakery(id);
        if (!owns(b)) throw new CotizArteForbiddenException("No administras esta repostería.");
        return b;
    }
    public Bakery lockBakery(Long id) {
        return bakeryRepositoryPort.findByIdForUpdate(id).orElseThrow(() -> new CotizArteNotFoundException("Repostería no encontrada."));
    }
    public Bakery lockOwnedBakery(Long id) {
        Bakery b = lockBakery(id);
        if (!owns(b)) throw new CotizArteForbiddenException("No administras esta repostería.");
        return b;
    }
    public void sameScope(Long actual, Long expected) {
        if (!Objects.equals(actual, expected)) throw new CotizArteNotFoundException("Recurso no encontrado en este ámbito.");
    }
    public void require(boolean condition, String message) {
        if (!condition) throw new CotizArteBadRequestException(message);
    }
    public void conflict(boolean condition, String message) {
        if (!condition) throw new CotizArteConflictException(message);
    }
}
