package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.domain.model.RecipeDetail;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.AvailabilitySlotRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class AvailabilitySlotWebMapper {
    public AvailabilitySlot toDomain(AvailabilitySlotRequest request) {
        return AvailabilitySlot.builder()
                .startDatetime(request.getStartDatetime())
                .endDatetime(request.getEndDatetime())
                .status(request.getStatus())
                .build();
    }
    public AvailabilitySlotResponse toResponse(AvailabilitySlot model) {
        return new AvailabilitySlotResponse(model.getId(),
                model.getBakeryId(),
                model.getStartDatetime(),
                model.getEndDatetime(),
                model.getStatus());
    }
}
