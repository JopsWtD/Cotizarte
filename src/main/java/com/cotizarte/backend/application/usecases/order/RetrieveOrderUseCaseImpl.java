package com.cotizarte.backend.application.usecases.order;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.application.port.out.OrderRepositoryPort;
import com.cotizarte.backend.application.port.in.order.IRetrieveOrderUseCase;
import com.cotizarte.backend.application.services.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveOrderUseCaseImpl implements IRetrieveOrderUseCase {
    private final OrderRepositoryPort orders;
    private final OperationsAccessService access;
    private final OrderAccessService orderAccess;
    @Override public Order getOrderById(Long id) { return orderAccess.read(id); }
    @Override public Page<Order> searchMyOrders(Pageable pageable) {
        Actor actor = access.actor(); access.customer(actor.id());
        return orders.findByCustomerId(actor.id(), pageable).map(orderAccess::withDetails);
    }
    @Override public Page<Order> searchBakeryOrders(Long bakeryId, Pageable pageable) {
        access.owner(bakeryId);
        return orders.findByBakeryId(bakeryId, pageable).map(orderAccess::withDetails);
    }
}
