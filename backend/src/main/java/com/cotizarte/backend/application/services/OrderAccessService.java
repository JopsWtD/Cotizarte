package com.cotizarte.backend.application.services;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.port.out.*;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class OrderAccessService {
    private final OperationsAccessService access;
    private final OrderRepositoryPort orders;
    private final OrderDetailRepositoryPort details;
    public Order load(Long id) {
        return orders.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Pedido no encontrado."));
    }
    public Order read(Long id) {
        Order order = load(id);
        Actor actor = access.actor();
        if (actor.role() == Role.CUSTOMER) access.customer(order.getCustomerId());
        else access.owner(order.getBakeryId());
        return withDetails(order);
    }
    public Order withDetails(Order order) {
        order.setDetails(details.findByOrderId(order.getId()));
        return order;
    }
}
