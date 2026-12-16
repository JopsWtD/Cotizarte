package com.cotizarte.backend.domain.service;

import java.math.*;
import java.util.*;
import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.domain.enums.MeasurementUnit;
import com.cotizarte.backend.domain.exception.*;

public final class RecipeCalculationService {
    private static final MathContext MC = MathContext.DECIMAL128;
    public Map<Long, BigDecimal> calculate(Recipe recipe, Map<Long, Ingredient> ingredients,
                                          BigDecimal finalWeightPerVariant, int quantity) {
        if (recipe.getWastePercentage() == null || recipe.getWastePercentage().signum() < 0
                || recipe.getWastePercentage().compareTo(BigDecimal.valueOf(20)) > 0
                || finalWeightPerVariant == null || finalWeightPerVariant.signum() <= 0 || quantity <= 0
                || recipe.getDetails() == null || recipe.getDetails().isEmpty()) {
            throw new CotizArteBadRequestException("Datos de producción inválidos.");
        }
        BigDecimal baseGrams = BigDecimal.ZERO;
        for (RecipeDetail detail : recipe.getDetails()) {
            Ingredient ingredient = ingredient(ingredients, detail.getIngredientId());
            if (detail.getQuantity() == null || detail.getQuantity().signum() <= 0) throw new CotizArteBadRequestException("Cantidad de receta inválida.");
            BigDecimal conversion = ingredient.getMeasurementUnit() == MeasurementUnit.GRAMS
                    ? BigDecimal.ONE : ingredient.getGramsPerUnit();
            if (conversion == null || conversion.signum() <= 0) throw new CotizArteBadRequestException("Conversión de ingrediente inválida.");
            baseGrams = baseGrams.add(detail.getQuantity().multiply(conversion, MC));
        }
        BigDecimal netGrams = finalWeightPerVariant.multiply(BigDecimal.valueOf(quantity), MC);
        BigDecimal yield = BigDecimal.ONE.subtract(recipe.getWastePercentage().movePointLeft(2));
        BigDecimal scaleFactor = netGrams.divide(yield, MC).divide(baseGrams, MC);
        Map<Long, BigDecimal> consumption = new LinkedHashMap<>();
        for (RecipeDetail detail : recipe.getDetails()) {
            consumption.merge(detail.getIngredientId(), detail.getQuantity().multiply(scaleFactor, MC), BigDecimal::add);
        }
        return consumption;
    }
    private Ingredient ingredient(Map<Long, Ingredient> ingredients, Long id) {
        Ingredient ingredient = ingredients.get(id);
        if (ingredient == null || !ingredient.isActive()) throw new CotizArteConflictException("Ingrediente no disponible: " + id);
        return ingredient;
    }
}
