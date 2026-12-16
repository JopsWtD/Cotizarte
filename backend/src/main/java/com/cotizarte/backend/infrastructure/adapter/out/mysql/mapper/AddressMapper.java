package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Address;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.AddressEntity;

public final class AddressMapper {

    private AddressMapper() {
    }

    public static AddressEntity toEntity(Address address) {

        if (address == null) return null;

        return AddressEntity.builder()
                .id(address.getId())
                .customerId(address.getCustomerId())
                .rawAddress(address.getRawAddress())
                .alias(address.getAlias())
                .landmark(address.getLandmark())
                .build();
    }

    public static Address toModel(AddressEntity entity) {

        if (entity == null) return null;

        return Address.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerId())
                .rawAddress(entity.getRawAddress())
                .alias(entity.getAlias())
                .landmark(entity.getLandmark())
                .build();
    }
}
