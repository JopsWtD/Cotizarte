package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

public record CreateOrderRequest(@NotNull @Positive Long addressId,
                                 @NotNull @Positive Long availabilitySlotId,
                                 @NotEmpty @Size(max = 100) List<@Valid @NotNull OrderLineRequest> items) {}
