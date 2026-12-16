package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.InvoiceDetail;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.InvoiceDetailEntity;

public final class InvoiceDetailMapper {
    private InvoiceDetailMapper() {}
    public static InvoiceDetailEntity toEntity(InvoiceDetail model) {
        if (model == null) return null;
        return InvoiceDetailEntity.builder()
                .id(model.getId())
                .invoiceId(model.getInvoiceId())
                .productVariantId(model.getProductVariantId())
                .description(model.getDescription())
                .quantity(model.getQuantity())
                .unitPrice(model.getUnitPrice())
                .subtotal(model.getSubtotal())
                .build();
    }
    public static InvoiceDetail toModel(InvoiceDetailEntity entity) {
        if (entity == null) return null;
        return InvoiceDetail.builder()
                .id(entity.getId())
                .invoiceId(entity.getInvoiceId())
                .productVariantId(entity.getProductVariantId())
                .description(entity.getDescription())
                .quantity(entity.getQuantity())
                .unitPrice(entity.getUnitPrice())
                .subtotal(entity.getSubtotal())
                .build();
    }
}
