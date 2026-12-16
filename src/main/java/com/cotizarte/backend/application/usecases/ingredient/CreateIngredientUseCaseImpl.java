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
import com.cotizarte.backend.application.port.in.ingredient.ICreateIngredientUseCase;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateIngredientUseCaseImpl implements ICreateIngredientUseCase {
    private final IngredientRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public Ingredient createIngredient(Long bakeryId, Ingredient model) {
        model.setId(null);
        access.lockOwnedBakery(bakeryId);
        model.setBakeryId(bakeryId);
        model.setActive(true);
        catalog.ingredient(model);
        return repository.save(model);
    }
}
