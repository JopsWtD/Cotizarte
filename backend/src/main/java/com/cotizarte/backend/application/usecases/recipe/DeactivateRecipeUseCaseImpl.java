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
import com.cotizarte.backend.application.port.in.recipe.IDeactivateRecipeUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateRecipeUseCaseImpl implements IDeactivateRecipeUseCase {
    private final RecipeRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;
    private final RecipeDetailRepositoryPort details;

    @Override public void deactivateRecipe(Long bakeryId, Long id) {
        access.lockOwnedBakery(bakeryId);
        Recipe existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        access.conflict(existing.isActive() != false, "El recurso ya está inactivo.");
        existing.setActive(false);
        existing.setUpdatedAt(LocalDateTime.now());
        repository.save(existing);
    }
    private Recipe load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Recipe no encontrado: " + id));
    }
}
