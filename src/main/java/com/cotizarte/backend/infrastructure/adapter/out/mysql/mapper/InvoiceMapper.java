package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Invoice;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.InvoiceEntity;

public final class InvoiceMapper {
    private InvoiceMapper() {}
    public static InvoiceEntity toEntity(Invoice model) {
        if (model == null) return null;
        return InvoiceEntity.builder()
                .id(model.getId())
                .orderId(model.getOrderId())
                .bakeryId(model.getBakeryId())
                .invoiceNumber(model.getInvoiceNumber())
                .totalAmount(model.getTotalAmount())
                .paymentStatus(model.getPaymentStatus())
                .issuedAt(model.getIssuedAt())
                .paidAt(model.getPaidAt())
                .build();
    }
    public static Invoice toModel(InvoiceEntity entity) {
        if (entity == null) return null;
        return Invoice.builder()
                .id(entity.getId())
                .orderId(entity.getOrderId())
                .bakeryId(entity.getBakeryId())
                .invoiceNumber(entity.getInvoiceNumber())
                .totalAmount(entity.getTotalAmount())
                .paymentStatus(entity.getPaymentStatus())
                .issuedAt(entity.getIssuedAt())
                .paidAt(entity.getPaidAt())
                .build();
    }
}
