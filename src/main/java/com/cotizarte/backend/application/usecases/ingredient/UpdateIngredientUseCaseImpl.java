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
import com.cotizarte.backend.application.port.in.ingredient.IUpdateIngredientUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateIngredientUseCaseImpl implements IUpdateIngredientUseCase {
    private final IngredientRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public Ingredient updateIngredient(Long bakeryId, Long id, Ingredient model) {
        access.lockOwnedBakery(bakeryId);
        Ingredient existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        existing.setName(model.getName());
        access.conflict(existing.getMeasurementUnit() == model.getMeasurementUnit(), "La unidad de medida de un ingrediente existente no puede modificarse.");
        existing.setMeasurementUnit(model.getMeasurementUnit());
        access.conflict(existing.getGramsPerUnit() == null ? model.getGramsPerUnit() == null : model.getGramsPerUnit() != null && existing.getGramsPerUnit().compareTo(model.getGramsPerUnit()) == 0, "La conversión del ingrediente existente no puede modificarse.");
        existing.setGramsPerUnit(model.getGramsPerUnit());
        existing.setStock(model.getStock());
        catalog.ingredient(existing);
        return repository.save(existing);
    }
    private Ingredient load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Ingredient no encontrado: " + id));
    }
}
