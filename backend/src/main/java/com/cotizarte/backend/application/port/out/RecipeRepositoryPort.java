package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.application.dto.*;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RecipeRepositoryPort {
    Recipe save(Recipe model);
    Optional<Recipe> findById(Long id);
    Page<Recipe> search(Long bakeryId, RecipeSearchCriteria criteria, Pageable pageable);
}
