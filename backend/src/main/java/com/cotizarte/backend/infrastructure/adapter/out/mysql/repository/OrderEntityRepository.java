package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.OrderEntity;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderEntityRepository extends JpaRepository<OrderEntity, Long> {
    Page<OrderEntity> findAllByCustomerId(Long customerId, Pageable pageable);
    Page<OrderEntity> findAllByBakeryId(Long bakeryId, Pageable pageable);
    Optional<OrderEntity> findByAvailabilitySlotId(Long slotId);
}
