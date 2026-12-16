package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Order;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.OrderEntity;

public final class OrderMapper {
    private OrderMapper() {}
    public static OrderEntity toEntity(Order model) {
        if (model == null) return null;
        return OrderEntity.builder()
                .id(model.getId())
                .customerId(model.getCustomerId())
                .bakeryId(model.getBakeryId())
                .addressId(model.getAddressId())
                .availabilitySlotId(model.getAvailabilitySlotId())
                .status(model.getStatus())
                .totalAmount(model.getTotalAmount())
                .deliveryAddress(model.getDeliveryAddress())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
    public static Order toModel(OrderEntity entity) {
        if (entity == null) return null;
        return Order.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerId())
                .bakeryId(entity.getBakeryId())
                .addressId(entity.getAddressId())
                .availabilitySlotId(entity.getAvailabilitySlotId())
                .status(entity.getStatus())
                .totalAmount(entity.getTotalAmount())
                .deliveryAddress(entity.getDeliveryAddress())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
