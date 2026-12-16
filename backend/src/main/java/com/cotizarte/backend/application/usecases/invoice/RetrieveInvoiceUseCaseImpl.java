package com.cotizarte.backend.application.usecases.invoice;

import com.cotizarte.backend.domain.model.Invoice;
import com.cotizarte.backend.domain.exception.CotizArteNotFoundException;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.application.port.in.invoice.IRetrieveInvoiceUseCase;
import com.cotizarte.backend.application.services.OrderAccessService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveInvoiceUseCaseImpl implements IRetrieveInvoiceUseCase {
    private final OrderAccessService orderAccess;
    private final InvoiceRepositoryPort invoices;
    private final InvoiceDetailRepositoryPort details;
    @Override public Invoice getInvoiceByOrderId(Long orderId) {
        orderAccess.read(orderId);
        Invoice invoice = invoices.findByOrderId(orderId).orElseThrow(() -> new CotizArteNotFoundException("Factura no encontrada."));
        invoice.setDetails(details.findByInvoiceId(invoice.getId()));
        return invoice;
    }
}
