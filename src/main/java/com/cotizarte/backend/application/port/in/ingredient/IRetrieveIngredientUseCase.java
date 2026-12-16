package com.cotizarte.backend.application.port.in.ingredient;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.application.dto.*;
import org.springframework.data.domain.*;

public interface IRetrieveIngredientUseCase {
    Ingredient getIngredientById(Long bakeryId, Long id);
    Page<Ingredient> search(Long bakeryId, IngredientSearchCriteria criteria, Pageable pageable);
}
