package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Size;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.SizeEntity;

public final class SizeMapper {

    private SizeMapper() {
    }

    public static SizeEntity toEntity(Size size) {

        if (size == null) return null;

        return SizeEntity.builder()
                .id(size.getId())
                .bakeryId(size.getBakeryId())
                .name(size.getName())
                .weight(size.getWeight())
                .active(size.isActive())
                .build();
    }

    public static Size toModel(SizeEntity entity) {

        if (entity == null) return null;

        return Size.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .name(entity.getName())
                .weight(entity.getWeight())
                .active(entity.isActive())
                .build();
    }
}
