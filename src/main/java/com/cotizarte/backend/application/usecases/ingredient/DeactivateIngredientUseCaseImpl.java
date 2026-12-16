package com.cotizarte.backend.application.usecases.ingredient;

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
import com.cotizarte.backend.application.port.in.ingredient.IDeactivateIngredientUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateIngredientUseCaseImpl implements IDeactivateIngredientUseCase {
    private final IngredientRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public void deactivateIngredient(Long bakeryId, Long id) {
        access.lockOwnedBakery(bakeryId);
        Ingredient existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        access.conflict(existing.isActive() != false, "El recurso ya está inactivo.");
        existing.setActive(false);

        repository.save(existing);
    }
    private Ingredient load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Ingredient no encontrado: " + id));
    }
}
