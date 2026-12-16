package com.cotizarte.backend.application.usecases.recipe;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.dto.*;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.application.services.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.cotizarte.backend.application.port.in.recipe.ICreateRecipeUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateRecipeUseCaseImpl implements ICreateRecipeUseCase {
    private final RecipeRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;
    private final RecipeDetailRepositoryPort details;

    @Override public Recipe createRecipe(Long bakeryId, Recipe model) {
        model.setId(null);
        access.lockOwnedBakery(bakeryId);
        model.setBakeryId(bakeryId);
        model.setActive(true);
        model.setCreatedAt(LocalDateTime.now());
        model.setUpdatedAt(model.getCreatedAt());
        catalog.recipe(model);
        Recipe saved = repository.save(model);
        List<RecipeDetail> rows = model.getDetails().stream().map(d -> RecipeDetail.builder()
                .recipeId(saved.getId()).ingredientId(d.getIngredientId()).quantity(d.getQuantity()).build()).toList();
        saved.setDetails(details.saveAll(rows));
        return saved;
    }
}
