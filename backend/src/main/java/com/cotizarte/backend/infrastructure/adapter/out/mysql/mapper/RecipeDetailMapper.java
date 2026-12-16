package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.RecipeDetail;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.RecipeDetailEntity;

public final class RecipeDetailMapper {
    private RecipeDetailMapper() {}
    public static RecipeDetailEntity toEntity(RecipeDetail model) {
        if (model == null) return null;
        return RecipeDetailEntity.builder()
                .recipeId(model.getRecipeId())
                .ingredientId(model.getIngredientId())
                .quantity(model.getQuantity())
                .build();
    }
    public static RecipeDetail toModel(RecipeDetailEntity entity) {
        if (entity == null) return null;
        return RecipeDetail.builder()
                .recipeId(entity.getRecipeId())
                .ingredientId(entity.getIngredientId())
                .quantity(entity.getQuantity())
                .build();
    }
}
