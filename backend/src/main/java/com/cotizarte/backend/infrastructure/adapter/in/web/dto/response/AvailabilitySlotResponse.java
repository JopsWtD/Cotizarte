package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

public record AvailabilitySlotResponse(
        Long id,
        Long bakeryId,
        LocalDateTime startDatetime,
        LocalDateTime endDatetime,
        AvailabilitySlotStatus status
) {}
