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
import com.cotizarte.backend.application.port.in.recipe.IUpdateRecipeUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRecipeUseCaseImpl implements IUpdateRecipeUseCase {
    private final RecipeRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;
    private final RecipeDetailRepositoryPort details;

    @Override public Recipe updateRecipe(Long bakeryId, Long id, Recipe model) {
        access.lockOwnedBakery(bakeryId);
        Recipe existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        existing.setName(model.getName());
        existing.setWastePercentage(model.getWastePercentage());
        existing.setDetails(model.getDetails());
        catalog.recipe(existing);
        existing.setUpdatedAt(LocalDateTime.now());
        Recipe saved = repository.save(existing);
        details.deleteByRecipeId(id);
        saved.setDetails(details.saveAll(model.getDetails().stream().map(d -> RecipeDetail.builder()
                .recipeId(id).ingredientId(d.getIngredientId()).quantity(d.getQuantity()).build()).toList()));
        return saved;
    }
    private Recipe load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Recipe no encontrado: " + id));
    }
}
