package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.domain.model.OrderDetail;
import com.cotizarte.backend.application.port.out.OrderDetailRepositoryPort;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.OrderDetailMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.OrderDetailEntityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class OrderDetailAdapter implements OrderDetailRepositoryPort {
    private final OrderDetailEntityRepository repository;
    @Override public List<OrderDetail> findByOrderId(Long orderId) {
        return repository.findAllByOrderId(orderId).stream().map(OrderDetailMapper::toModel).toList();
    }
    @Override public List<OrderDetail> saveAll(List<OrderDetail> models) {
        return repository.saveAll(models.stream().map(OrderDetailMapper::toEntity).toList()).stream().map(OrderDetailMapper::toModel).toList();
    }
}
