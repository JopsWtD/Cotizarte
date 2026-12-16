package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.OrderStatus;

public record OrderResponse(Long id, Long customerId, Long bakeryId, Long addressId,
                            Long availabilitySlotId, OrderStatus status, BigDecimal totalAmount,
                            String deliveryAddress, LocalDateTime createdAt, LocalDateTime updatedAt,
                            List<OrderDetailResponse> details) {}
