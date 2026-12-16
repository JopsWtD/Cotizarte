package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.application.dto.*;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IngredientRepositoryPort {
    Ingredient save(Ingredient model);
    Optional<Ingredient> findById(Long id);
    Page<Ingredient> search(Long bakeryId, IngredientSearchCriteria criteria, Pageable pageable);
}
