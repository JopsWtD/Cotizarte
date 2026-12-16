package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.domain.model.RecipeDetail;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.RecipeRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class RecipeWebMapper {
    public Recipe toDomain(RecipeRequest request) {
        return Recipe.builder()
                .name(request.getName())
                .wastePercentage(request.getWastePercentage())
                .details(request.getDetails().stream().map(d -> RecipeDetail.builder().ingredientId(d.getIngredientId()).quantity(d.getQuantity()).build()).toList())
                .build();
    }
    public RecipeResponse toResponse(Recipe model) {
        return new RecipeResponse(model.getId(),
                model.getBakeryId(),
                model.getName(),
                model.getWastePercentage(),
                model.isActive(),
                model.getCreatedAt(),
                model.getUpdatedAt(),
                model.getDetails().stream().map(d -> new RecipeDetailResponse(d.getIngredientId(), d.getQuantity())).toList());
    }
}
