package com.cotizarte.backend.domain.service;

import com.cotizarte.backend.domain.enums.MeasurementUnit;
import com.cotizarte.backend.domain.exception.CotizArteBadRequestException;
import com.cotizarte.backend.domain.model.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class RecipeCalculationServiceTest {
    private final RecipeCalculationService service = new RecipeCalculationService();
    @Test void scalesGramsAndUnitsWithWasteAndQuantity() {
        Ingredient flour = Ingredient.builder().id(1L).measurementUnit(MeasurementUnit.GRAMS).active(true).build();
        Ingredient eggs = Ingredient.builder().id(2L).measurementUnit(MeasurementUnit.UNIT).gramsPerUnit(new BigDecimal("50")).active(true).build();
        Recipe recipe = Recipe.builder().wastePercentage(new BigDecimal("10"))
                .details(List.of(RecipeDetail.builder().ingredientId(1L).quantity(new BigDecimal("500")).build(),
                        RecipeDetail.builder().ingredientId(2L).quantity(new BigDecimal("2")).build())).build();
        Map<Long, BigDecimal> result = service.calculate(recipe, Map.of(1L, flour, 2L, eggs), new BigDecimal("540"), 2);
        assertEquals(0, result.get(1L).compareTo(new BigDecimal("1000")));
        assertEquals(0, result.get(2L).compareTo(new BigDecimal("4")));
    }
    @Test void rejectsInvalidWaste() {
        Recipe recipe = Recipe.builder().wastePercentage(new BigDecimal("21")).details(List.of()).build();
        assertThrows(CotizArteBadRequestException.class, () -> service.calculate(recipe, Map.of(), BigDecimal.TEN, 1));
    }
}
