package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.InvoiceDetail;
import com.cotizarte.backend.application.port.out.InvoiceDetailRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.InvoiceDetailMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.InvoiceDetailEntityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class InvoiceDetailAdapter implements InvoiceDetailRepositoryPort {
    private final InvoiceDetailEntityRepository repository;
    @Override public List<InvoiceDetail> findByInvoiceId(Long invoiceId) {
        return repository.findAllByInvoiceId(invoiceId).stream().map(InvoiceDetailMapper::toModel).toList();
    }
    @Override public List<InvoiceDetail> saveAll(List<InvoiceDetail> models) {
        return repository.saveAll(models.stream().map(InvoiceDetailMapper::toEntity).toList()).stream().map(InvoiceDetailMapper::toModel).toList();
    }
}
