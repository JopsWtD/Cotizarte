package com.cotizarte.backend.application.port.in.invoice;

import com.cotizarte.backend.domain.model.Invoice;

public interface IMarkInvoicePaidUseCase { Invoice markPaid(Long bakeryId, Long orderId); }
