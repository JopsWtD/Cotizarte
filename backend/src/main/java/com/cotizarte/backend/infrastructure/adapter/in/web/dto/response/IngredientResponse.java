package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

public record IngredientResponse(
        Long id,
        Long bakeryId,
        String name,
        MeasurementUnit measurementUnit,
        BigDecimal gramsPerUnit,
        BigDecimal stock,
        boolean active
) {}
