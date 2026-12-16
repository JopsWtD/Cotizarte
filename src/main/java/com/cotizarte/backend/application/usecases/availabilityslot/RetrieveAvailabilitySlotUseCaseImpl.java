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
import com.cotizarte.backend.application.port.in.availabilityslot.IRetrieveAvailabilitySlotUseCase;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveAvailabilitySlotUseCaseImpl implements IRetrieveAvailabilitySlotUseCase {
    private final AvailabilitySlotRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public AvailabilitySlot getAvailabilitySlotById(Long bakeryId, Long id) {
        Bakery bakery = access.readBakery(bakeryId);
        AvailabilitySlot existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        if (!access.owns(bakery) && existing.getStatus() != AvailabilitySlotStatus.AVAILABLE) throw new CotizArteNotFoundException("Horario no disponible.");
        return existing;
    }
    @Override public Page<AvailabilitySlot> search(Long bakeryId, AvailabilitySlotSearchCriteria criteria, Pageable pageable) {
        Bakery bakery = access.readBakery(bakeryId);
        if (!access.owns(bakery)) criteria.setStatus(AvailabilitySlotStatus.AVAILABLE);
        return repository.search(bakeryId, criteria, pageable);
    }
    private AvailabilitySlot load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("AvailabilitySlot no encontrado: " + id));
    }
}
