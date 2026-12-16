package com.cotizarte.backend.application.services;

import com.cotizarte.backend.domain.model.*;
import com.cotizarte.backend.application.port.out.*;
import com.cotizarte.backend.domain.exception.*;
import com.cotizarte.backend.domain.service.RecipeCalculationService;
import java.util.*;
import java.math.*;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class InventoryConsumptionService {
    private final ProductVariantRepositoryPort variants;
    private final RecipeRepositoryPort recipes;
    private final RecipeDetailRepositoryPort recipeDetails;
    private final IngredientRepositoryPort ingredients;
    private final OperationsAccessService access;
    private final RecipeCalculationService calculation = new RecipeCalculationService();
    public void checkAvailable(Order order) { apply(order, false); }
    public void consume(Order order) { apply(order, true); }
    private void apply(Order order, boolean consume) {
        // Caller holds the bakery row lock and an active transaction.
        Map<Long, Ingredient> loaded = new HashMap<>();
        Map<Long, BigDecimal> needed = new HashMap<>();
        for (OrderDetail line : order.getDetails()) {
            ProductVariant variant = variants.findById(line.getProductVariantId()).orElseThrow(() -> new CotizArteNotFoundException("Variante no encontrada."));
            Recipe recipe = recipes.findById(variant.getRecipeId()).orElseThrow(() -> new CotizArteNotFoundException("Receta no encontrada."));
            access.sameScope(recipe.getBakeryId(), order.getBakeryId());
            access.conflict(recipe.isActive(), "La receta del producto está inactiva.");
            recipe.setDetails(recipeDetails.findByRecipeId(recipe.getId()));
            for (RecipeDetail rd : recipe.getDetails()) {
                Ingredient ingredient = loaded.computeIfAbsent(rd.getIngredientId(), id -> ingredients.findById(id).orElseThrow(() -> new CotizArteNotFoundException("Ingrediente no encontrado.")));
                access.sameScope(ingredient.getBakeryId(), order.getBakeryId());
            }
            calculation.calculate(recipe, loaded, line.getFinalWeight(), line.getQuantity())
                    .forEach((id, quantity) -> needed.merge(id, quantity, BigDecimal::add));
        }
        // Round consumption once, up to the DB stock scale; validate all before modifying any.
        needed.replaceAll((id, quantity) -> quantity.setScale(4, RoundingMode.CEILING));
        needed.forEach((id, quantity) -> access.conflict(loaded.get(id).getStock().compareTo(quantity) >= 0,
                "Stock insuficiente para: " + loaded.get(id).getName()));
        if (!consume) return;
        needed.forEach((id, quantity) -> {
            Ingredient ingredient = loaded.get(id);
            ingredient.setStock(ingredient.getStock().subtract(quantity));
            ingredients.save(ingredient);
        });
    }
}
