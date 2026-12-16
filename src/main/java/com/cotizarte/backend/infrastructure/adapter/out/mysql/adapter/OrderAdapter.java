package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.Order;
import com.cotizarte.backend.application.port.out.OrderRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.OrderEntityRepository;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.OrderMapper;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component @RequiredArgsConstructor
public class OrderAdapter implements OrderRepositoryPort {
    private final OrderEntityRepository repository;
    @Override public Order save(Order model) { return OrderMapper.toModel(repository.save(OrderMapper.toEntity(model))); }
    @Override public Optional<Order> findById(Long id) { return repository.findById(id).map(OrderMapper::toModel); }
    @Override public Page<Order> findByCustomerId(Long customerId, Pageable pageable) { return repository.findAllByCustomerId(customerId, pageable).map(OrderMapper::toModel); }
    @Override public Page<Order> findByBakeryId(Long bakeryId, Pageable pageable) { return repository.findAllByBakeryId(bakeryId, pageable).map(OrderMapper::toModel); }
    @Override public Optional<Order> findByAvailabilitySlotId(Long slotId) { return repository.findByAvailabilitySlotId(slotId).map(OrderMapper::toModel); }
}
