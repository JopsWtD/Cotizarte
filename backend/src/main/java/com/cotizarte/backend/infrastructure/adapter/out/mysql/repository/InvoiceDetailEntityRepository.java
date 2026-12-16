package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceDetailEntityRepository extends JpaRepository<InvoiceDetailEntity, Long> {
    List<InvoiceDetailEntity> findAllByInvoiceId(Long invoiceId);
}
