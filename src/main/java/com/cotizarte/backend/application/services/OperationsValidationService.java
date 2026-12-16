package com.cotizarte.backend.application.services;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.application.port.out.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class OperationsValidationService {
    private final OperationsAccessService access;
    private final IngredientRepositoryPort ingredients;
    private final AvailabilitySlotRepositoryPort slots;
    public void ingredient(Ingredient ingredient) {
        boolean unit = ingredient.getMeasurementUnit() == MeasurementUnit.UNIT;
        access.require(unit ? ingredient.getGramsPerUnit() != null && ingredient.getGramsPerUnit().signum() > 0
                : ingredient.getGramsPerUnit() == null, "GRAMS no admite gramsPerUnit; UNIT exige gramos por unidad positivos.");
    }
    public void recipe(Recipe recipe) {
        access.require(recipe.getDetails() != null && !recipe.getDetails().isEmpty(), "La receta debe tener ingredientes.");
        Set<Long> ids = new HashSet<>();
        for (RecipeDetail detail : recipe.getDetails()) {
            access.require(ids.add(detail.getIngredientId()), "No se puede repetir un ingrediente en la receta.");
            Ingredient ingredient = ingredients.findById(detail.getIngredientId()).orElseThrow(() -> new CotizArteNotFoundException("Ingrediente no encontrado."));
            access.sameScope(ingredient.getBakeryId(), recipe.getBakeryId());
            access.conflict(ingredient.isActive(), "La receta contiene un ingrediente inactivo.");
            access.require(detail.getQuantity() != null && detail.getQuantity().signum() > 0, "La cantidad de ingrediente debe ser positiva.");
        }
    }
    public void slot(AvailabilitySlot slot) {
        access.require(slot.getStartDatetime() != null && slot.getEndDatetime() != null && slot.getStartDatetime().isBefore(slot.getEndDatetime()), "La fecha de inicio debe ser anterior a la fecha de fin.");
        access.require(slot.getStartDatetime().isAfter(java.time.LocalDateTime.now()), "La franja debe iniciar en el futuro.");
        access.require(slot.getStatus() != AvailabilitySlotStatus.RESERVED, "RESERVED solo puede asignarse desde un pedido.");
        access.conflict(!slots.overlaps(slot.getBakeryId(), slot.getStartDatetime(), slot.getEndDatetime(), slot.getId()), "El horario se solapa con otro horario.");
    }
}
