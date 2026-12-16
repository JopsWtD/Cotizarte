package com.cotizarte.backend.domain.service;
import com.cotizarte.backend.domain.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OrderTransitionServiceTest {
    private final OrderTransitionService service = new OrderTransitionService();
    @Test void allowsTheProductionSequence() {
        assertTrue(service.isAllowed(OrderStatus.PENDING, OrderStatus.IN_PROGRESS));
        assertTrue(service.isAllowed(OrderStatus.IN_PROGRESS, OrderStatus.READY));
        assertTrue(service.isAllowed(OrderStatus.READY, OrderStatus.COMPLETED));
    }
    @Test void preventsRepeatedConsumptionAndInvalidCancellation() {
        assertFalse(service.isAllowed(OrderStatus.IN_PROGRESS, OrderStatus.IN_PROGRESS));
        assertFalse(service.isAllowed(OrderStatus.IN_PROGRESS, OrderStatus.CANCELLED));
        assertFalse(service.isAllowed(OrderStatus.COMPLETED, OrderStatus.PENDING));
        assertTrue(service.isAllowed(OrderStatus.PENDING, OrderStatus.CANCELLED));
    }
}
