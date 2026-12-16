package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Invoice;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class InvoiceWebMapper {
    public InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(invoice.getId(), invoice.getOrderId(), invoice.getBakeryId(), invoice.getInvoiceNumber(), invoice.getTotalAmount(), invoice.getPaymentStatus(), invoice.getIssuedAt(), invoice.getPaidAt(),
                invoice.getDetails().stream().map(d -> new InvoiceDetailResponse(d.getId(), d.getProductVariantId(), d.getDescription(), d.getQuantity(), d.getUnitPrice(), d.getSubtotal())).toList());
    }
}
