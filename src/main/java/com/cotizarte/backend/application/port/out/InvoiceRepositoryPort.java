package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Invoice;
import java.util.Optional;
import org.springframework.data.domain.*;

public interface InvoiceRepositoryPort {
    Invoice save(Invoice model);
    Optional<Invoice> findById(Long id);
    Optional<Invoice> findByOrderId(Long orderId);
}
