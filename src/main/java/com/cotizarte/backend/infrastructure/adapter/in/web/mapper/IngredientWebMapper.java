package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.domain.model.RecipeDetail;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.IngredientRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class IngredientWebMapper {
    public Ingredient toDomain(IngredientRequest request) {
        return Ingredient.builder()
                .name(request.getName())
                .measurementUnit(request.getMeasurementUnit())
                .gramsPerUnit(request.getGramsPerUnit())
                .stock(request.getStock())
                .build();
    }
    public IngredientResponse toResponse(Ingredient model) {
        return new IngredientResponse(model.getId(),
                model.getBakeryId(),
                model.getName(),
                model.getMeasurementUnit(),
                model.getGramsPerUnit(),
                model.getStock(),
                model.isActive());
    }
}
