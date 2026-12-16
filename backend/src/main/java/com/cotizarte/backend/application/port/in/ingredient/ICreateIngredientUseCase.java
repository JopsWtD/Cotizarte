package com.cotizarte.backend.application.port.in.ingredient;

import com.cotizarte.backend.domain.model.Ingredient;
import com.cotizarte.backend.application.dto.*;
import org.springframework.data.domain.*;

public interface ICreateIngredientUseCase {
    Ingredient createIngredient(Long bakeryId, Ingredient model);
}
