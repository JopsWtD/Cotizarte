package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

public record OrderLineRequest(@NotNull @Positive Long productVariantId,
                               @NotNull @Positive @Max(1000) Integer quantity) {}
