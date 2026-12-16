package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.RecipeEntity;

public final class RecipeMapper {
    private RecipeMapper() {}
    public static RecipeEntity toEntity(Recipe model) {
        if (model == null) return null;
        return RecipeEntity.builder()
                .id(model.getId())
                .bakeryId(model.getBakeryId())
                .name(model.getName())
                .wastePercentage(model.getWastePercentage())
                .active(model.isActive())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
    public static Recipe toModel(RecipeEntity entity) {
        if (entity == null) return null;
        return Recipe.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .name(entity.getName())
                .wastePercentage(entity.getWastePercentage())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
