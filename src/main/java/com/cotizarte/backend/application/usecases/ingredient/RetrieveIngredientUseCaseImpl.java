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
import com.cotizarte.backend.application.port.in.ingredient.IRetrieveIngredientUseCase;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetrieveIngredientUseCaseImpl implements IRetrieveIngredientUseCase {
    private final IngredientRepositoryPort repository;
    private final OperationsAccessService access;
    private final OperationsValidationService catalog;

    @Override public Ingredient getIngredientById(Long bakeryId, Long id) {
        Bakery bakery = access.owner(bakeryId);
        Ingredient existing = load(id);
        access.sameScope(existing.getBakeryId(), bakeryId);
        return existing;
    }
    @Override public Page<Ingredient> search(Long bakeryId, IngredientSearchCriteria criteria, Pageable pageable) {
        Bakery bakery = access.owner(bakeryId);
        return repository.search(bakeryId, criteria, pageable);
    }
    private Ingredient load(Long id) {
        return repository.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Ingredient no encontrado: " + id));
    }
}
