package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

public record RecipeResponse(
        Long id,
        Long bakeryId,
        String name,
        BigDecimal wastePercentage,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<RecipeDetailResponse> details
) {}
