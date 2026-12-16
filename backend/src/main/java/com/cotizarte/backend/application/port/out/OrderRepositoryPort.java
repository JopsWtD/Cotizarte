package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Order;
import java.util.Optional;
import org.springframework.data.domain.*;

public interface OrderRepositoryPort {
    Order save(Order model);
    Optional<Order> findById(Long id);
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    Page<Order> findByBakeryId(Long bakeryId, Pageable pageable);
    Optional<Order> findByAvailabilitySlotId(Long slotId);
}
