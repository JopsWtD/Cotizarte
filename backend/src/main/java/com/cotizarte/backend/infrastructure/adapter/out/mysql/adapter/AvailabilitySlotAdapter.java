package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.out.AvailabilitySlotRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.AvailabilitySlotEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.AvailabilitySlotMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.AvailabilitySlotSpecification;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AvailabilitySlotAdapter implements AvailabilitySlotRepositoryPort {
    private final AvailabilitySlotEntityRepository repository;
    @Override public AvailabilitySlot save(AvailabilitySlot model) {
        return AvailabilitySlotMapper.toModel(repository.save(AvailabilitySlotMapper.toEntity(model)));
    }
    @Override public Optional<AvailabilitySlot> findById(Long id) {
        return repository.findById(id).map(AvailabilitySlotMapper::toModel);
    }
    @Override public Page<AvailabilitySlot> search(Long bakeryId, AvailabilitySlotSearchCriteria criteria, Pageable pageable) {
        return repository.findAll(AvailabilitySlotSpecification.scopeIs(bakeryId)
                .and(AvailabilitySlotSpecification.statusIs(criteria.getStatus())), pageable).map(AvailabilitySlotMapper::toModel);
    }
    @Override public boolean overlaps(Long bakeryId, LocalDateTime start, LocalDateTime end, Long excludedId) {
        return repository.countOverlaps(bakeryId, start, end, excludedId) > 0;
    }
    @Override public void deleteById(Long id) { repository.deleteById(id); }
}
