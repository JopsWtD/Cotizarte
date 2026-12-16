package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.AvailabilitySlot;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.AvailabilitySlotEntity;

public final class AvailabilitySlotMapper {
    private AvailabilitySlotMapper() {}
    public static AvailabilitySlotEntity toEntity(AvailabilitySlot model) {
        if (model == null) return null;
        return AvailabilitySlotEntity.builder()
                .id(model.getId())
                .bakeryId(model.getBakeryId())
                .startDatetime(model.getStartDatetime())
                .endDatetime(model.getEndDatetime())
                .status(model.getStatus())
                .build();
    }
    public static AvailabilitySlot toModel(AvailabilitySlotEntity entity) {
        if (entity == null) return null;
        return AvailabilitySlot.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .startDatetime(entity.getStartDatetime())
                .endDatetime(entity.getEndDatetime())
                .status(entity.getStatus())
                .build();
    }
}
