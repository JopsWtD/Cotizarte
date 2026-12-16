package com.cotizarte.backend.application.port.in.availabilityslot;

import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.application.dto.*;
import org.springframework.data.domain.*;

public interface IRetrieveAvailabilitySlotUseCase {
    AvailabilitySlot getAvailabilitySlotById(Long bakeryId, Long id);
    Page<AvailabilitySlot> search(Long bakeryId, AvailabilitySlotSearchCriteria criteria, Pageable pageable);
}
