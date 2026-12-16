package com.cotizarte.backend.application.usecases.availabilityslot;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.application.services.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.cotizarte.backend.application.port.in.availabilityslot.IUpdateAvailabilitySlotUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateAvailabilitySlotUseCaseImpl implements IUpdateAvailabilitySlotUseCase {
    private final AvailabilitySlotRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;
    private final OrderRepositoryPort orders;

    @Override public AvailabilitySlot updateAvailabilitySlot(Long bakeryId, Long id, AvailabilitySlot model) {
        access.lockOwnedBakery(bakeryId);
        AvailabilitySlot existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        access.conflict(orders.findByAvailabilitySlotId(id).isEmpty(), "Una franja asociada a un pedido no puede modificarse ni eliminarse.");
        access.conflict(existing.getStatus() != AvailabilitySlotStatus.RESERVED, "No se puede editar una franja reservada.");
        existing.setStartDatetime(model.getStartDatetime());
        existing.setEndDatetime(model.getEndDatetime());
        existing.setStatus(model.getStatus());
        catalog.slot(existing);
        return repository.save(existing);
    }
    private AvailabilitySlot load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("AvailabilitySlot no encontrado: " + id));
    }
}
