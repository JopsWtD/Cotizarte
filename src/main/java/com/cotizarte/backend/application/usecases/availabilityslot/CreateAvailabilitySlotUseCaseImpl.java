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
import com.cotizarte.backend.application.port.in.availabilityslot.ICreateAvailabilitySlotUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateAvailabilitySlotUseCaseImpl implements ICreateAvailabilitySlotUseCase {
    private final AvailabilitySlotRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public AvailabilitySlot createAvailabilitySlot(Long bakeryId, AvailabilitySlot model) {
        model.setId(null);
        access.lockOwnedBakery(bakeryId);
        model.setBakeryId(bakeryId);
        catalog.slot(model);
        return repository.save(model);
    }
}
