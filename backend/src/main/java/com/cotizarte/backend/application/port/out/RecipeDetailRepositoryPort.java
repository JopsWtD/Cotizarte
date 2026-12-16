package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.RecipeDetail;
import java.util.List;

public interface RecipeDetailRepositoryPort {
    List<RecipeDetail> findByRecipeId(Long recipeId);
    List<RecipeDetail> saveAll(List<RecipeDetail> models);
    void deleteByRecipeId(Long recipeId);
}
