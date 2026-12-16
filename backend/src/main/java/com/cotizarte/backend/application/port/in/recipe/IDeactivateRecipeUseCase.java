package com.cotizarte.backend.application.port.in.recipe;

import com.cotizarte.backend.domain.model.Recipe;
import com.cotizarte.backend.application.dto.*;
import org.springframework.data.domain.*;

public interface IDeactivateRecipeUseCase {
    void deactivateRecipe(Long bakeryId, Long id);
}
