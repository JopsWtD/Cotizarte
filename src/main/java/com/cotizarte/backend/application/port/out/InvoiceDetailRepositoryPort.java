package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.InvoiceDetail;
import java.util.List;

public interface InvoiceDetailRepositoryPort {
    List<InvoiceDetail> findByInvoiceId(Long invoiceId);
    List<InvoiceDetail> saveAll(List<InvoiceDetail> models);
}
