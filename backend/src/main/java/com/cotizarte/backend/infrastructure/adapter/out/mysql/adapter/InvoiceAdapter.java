package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.Invoice;
import com.cotizarte.backend.application.port.out.InvoiceRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.InvoiceEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.InvoiceMapper;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component @RequiredArgsConstructor
public class InvoiceAdapter implements InvoiceRepositoryPort {
    private final InvoiceEntityRepository repository;
    @Override public Invoice save(Invoice model) { return InvoiceMapper.toModel(repository.save(InvoiceMapper.toEntity(model))); }
    @Override public Optional<Invoice> findById(Long id) { return repository.findById(id).map(InvoiceMapper::toModel); }
    @Override public Optional<Invoice> findByOrderId(Long orderId) { return repository.findByOrderId(orderId).map(InvoiceMapper::toModel); }
}
