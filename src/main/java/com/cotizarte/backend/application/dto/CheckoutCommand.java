package com.cotizarte.backend.application.dto;

import java.util.List;

public record CheckoutCommand(Long addressId, Long availabilitySlotId, List<OrderLineCommand> items) {}
