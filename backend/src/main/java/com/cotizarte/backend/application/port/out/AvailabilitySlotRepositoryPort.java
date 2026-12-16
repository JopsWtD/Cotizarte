package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.application.dto.*;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AvailabilitySlotRepositoryPort {
    AvailabilitySlot save(AvailabilitySlot model);
    Optional<AvailabilitySlot> findById(Long id);
    Page<AvailabilitySlot> search(Long bakeryId, AvailabilitySlotSearchCriteria criteria, Pageable pageable);
    boolean overlaps(Long bakeryId, LocalDateTime start, LocalDateTime end, Long excludedId);
    void deleteById(Long id);
}
