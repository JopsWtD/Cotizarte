package com.cotizarte.backend.application.usecases.invoice;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.exception.CotizArteNotFoundException;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.application.port.in.invoice.IMarkInvoicePaidUseCase;
import com.cotizarte.backend.application.services.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
@Transactional
public class MarkInvoicePaidUseCaseImpl implements IMarkInvoicePaidUseCase {
    private final OperationsAccessService access;
    private final OrderAccessService orderAccess;
    private final InvoiceRepositoryPort invoices;
    private final InvoiceDetailRepositoryPort details;
    @Override public Invoice markPaid(Long bakeryId, Long orderId) {
        access.lockOwnedBakery(bakeryId);
        Order order = orderAccess.load(orderId);
        access.sameScope(order.getBakeryId(), bakeryId);
        access.conflict(order.getStatus() != OrderStatus.CANCELLED, "El pedido está cancelado.");
        Invoice invoice = invoices.findByOrderId(orderId).orElseThrow(() -> new CotizArteNotFoundException("Factura no encontrada."));
        access.conflict(invoice.getPaymentStatus() == PaymentStatus.PENDING, "La factura no está pendiente.");
        invoice.setPaymentStatus(PaymentStatus.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        Invoice saved = invoices.save(invoice);
        saved.setDetails(details.findByInvoiceId(saved.getId()));
        return saved;
    }
}
