package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.IngredientEntity;

public final class IngredientMapper {
    private IngredientMapper() {}
    public static IngredientEntity toEntity(Ingredient model) {
        if (model == null) return null;
        return IngredientEntity.builder()
                .id(model.getId())
                .bakeryId(model.getBakeryId())
                .name(model.getName())
                .measurementUnit(model.getMeasurementUnit())
                .gramsPerUnit(model.getGramsPerUnit())
                .stock(model.getStock())
                .active(model.isActive())
                .build();
    }
    public static Ingredient toModel(IngredientEntity entity) {
        if (entity == null) return null;
        return Ingredient.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .name(entity.getName())
                .measurementUnit(entity.getMeasurementUnit())
                .gramsPerUnit(entity.getGramsPerUnit())
                .stock(entity.getStock())
                .active(entity.isActive())
                .build();
    }
}
