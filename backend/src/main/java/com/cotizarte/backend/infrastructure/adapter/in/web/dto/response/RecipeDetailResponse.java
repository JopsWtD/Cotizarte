package com.cotizarte.backend.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;

public record RecipeDetailResponse(Long ingredientId, BigDecimal quantity) {}
