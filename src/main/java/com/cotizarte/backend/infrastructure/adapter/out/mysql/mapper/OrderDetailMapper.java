package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.OrderDetail;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.OrderDetailEntity;

public final class OrderDetailMapper {
    private OrderDetailMapper() {}
    public static OrderDetailEntity toEntity(OrderDetail model) {
        if (model == null) return null;
        return OrderDetailEntity.builder()
                .id(model.getId())
                .orderId(model.getOrderId())
                .productVariantId(model.getProductVariantId())
                .unitPrice(model.getUnitPrice())
                .quantity(model.getQuantity())
                .unitsPerVariant(model.getUnitsPerVariant())
                .finalWeight(model.getFinalWeight())
                .subtotal(model.getSubtotal())
                .build();
    }
    public static OrderDetail toModel(OrderDetailEntity entity) {
        if (entity == null) return null;
        return OrderDetail.builder()
                .id(entity.getId())
                .orderId(entity.getOrderId())
                .productVariantId(entity.getProductVariantId())
                .unitPrice(entity.getUnitPrice())
                .quantity(entity.getQuantity())
                .unitsPerVariant(entity.getUnitsPerVariant())
                .finalWeight(entity.getFinalWeight())
                .subtotal(entity.getSubtotal())
                .build();
    }
}
