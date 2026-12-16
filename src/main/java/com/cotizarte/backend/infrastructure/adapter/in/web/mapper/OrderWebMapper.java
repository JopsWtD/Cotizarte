package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Order;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.CreateOrderRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class OrderWebMapper {
    public CheckoutCommand toCommand(CreateOrderRequest request) {
        return new CheckoutCommand(request.addressId(), request.availabilitySlotId(),
                request.items().stream().map(item -> new OrderLineCommand(item.productVariantId(), item.quantity())).toList());
    }
    public OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getBakeryId(), order.getAddressId(),
                order.getAvailabilitySlotId(), order.getStatus(), order.getTotalAmount(), order.getDeliveryAddress(), order.getCreatedAt(), order.getUpdatedAt(),
                order.getDetails().stream().map(d -> new OrderDetailResponse(d.getId(), d.getProductVariantId(), d.getUnitPrice(), d.getQuantity(), d.getUnitsPerVariant(), d.getFinalWeight(), d.getSubtotal())).toList());
    }
}
