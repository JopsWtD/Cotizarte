package com.cotizarte.backend.domain.service;

import com.cotizarte.backend.domain.enums.OrderStatus;

public final class OrderTransitionService {
    public boolean isAllowed(OrderStatus current, OrderStatus target) {
        if (current == null || target == null) return false;
        return switch (current) {
            case PENDING -> target == OrderStatus.IN_PROGRESS || target == OrderStatus.CANCELLED;
            case IN_PROGRESS -> target == OrderStatus.READY;
            case READY -> target == OrderStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
