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
import com.cotizarte.backend.application.port.in.recipe.IRetrieveRecipeUseCase;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveRecipeUseCaseImpl implements IRetrieveRecipeUseCase {
    private final RecipeRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;
    private final RecipeDetailRepositoryPort details;

    @Override public Recipe getRecipeById(Long bakeryId, Long id) {
        Bakery bakery = access.owner(bakeryId);
        Recipe existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        existing.setDetails(details.findByRecipeId(existing.getId()));
        return existing;
    }
    @Override public Page<Recipe> search(Long bakeryId, RecipeSearchCriteria criteria, Pageable pageable) {
        Bakery bakery = access.owner(bakeryId);
        return repository.search(bakeryId, criteria, pageable).map(item -> { item.setDetails(details.findByRecipeId(item.getId())); return item; });
    }
    private Recipe load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Recipe no encontrado: " + id));
    }
}
