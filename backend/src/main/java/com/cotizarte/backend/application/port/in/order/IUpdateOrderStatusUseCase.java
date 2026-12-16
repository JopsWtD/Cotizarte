package com.cotizarte.backend.application.port.in.order;

import com.cotizarte.backend.domain.model.Order;
import com.cotizarte.backend.domain.enums.OrderStatus;

public interface IUpdateOrderStatusUseCase { Order updateStatus(Long bakeryId, Long orderId, OrderStatus status); }
