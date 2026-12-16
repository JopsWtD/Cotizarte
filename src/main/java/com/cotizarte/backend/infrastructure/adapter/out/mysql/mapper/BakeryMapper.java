package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Bakery;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.BakeryEntity;

public final class BakeryMapper {

    private BakeryMapper() {
    }

    public static BakeryEntity toEntity(Bakery bakery) {

        if (bakery == null) return null;

        return BakeryEntity.builder()
                .id(bakery.getId())
                .adminId(bakery.getAdminId())
                .name(bakery.getName())
                .logo(bakery.getLogo())
                .address(bakery.getAddress())
                .phone(bakery.getPhone())
                .description(bakery.getDescription())
                .active(bakery.isActive())
                .build();
    }

    public static Bakery toModel(BakeryEntity entity) {

        if (entity == null) return null;

        return Bakery.builder()
                .id(entity.getId())
                .adminId(entity.getAdminId())
                .name(entity.getName())
                .logo(entity.getLogo())
                .address(entity.getAddress())
                .phone(entity.getPhone())
                .description(entity.getDescription())
                .active(entity.isActive())
                .build();
    }
}
