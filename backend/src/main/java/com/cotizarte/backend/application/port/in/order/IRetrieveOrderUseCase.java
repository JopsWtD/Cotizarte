package com.cotizarte.backend.application.port.in.order;

import com.cotizarte.backend.domain.model.Order;
import org.springframework.data.domain.*;

public interface IRetrieveOrderUseCase {
    Order getOrderById(Long id);
    Page<Order> searchMyOrders(Pageable pageable);
    Page<Order> searchBakeryOrders(Long bakeryId, Pageable pageable);
}
