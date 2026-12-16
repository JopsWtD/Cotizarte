package com.cotizarte.backend.application.port.out;

/**
 * Consulta mínima sobre recetas que necesita el catálogo para validar variantes.
 * El módulo de recetas (Ingredient/Recipe) pertenece a otra rama; este puerto evita duplicar su modelo.
 */
public interface RecipeReferencePort {

    boolean existsActiveRecipeInBakery(Long recipeId, Long bakeryId);
}
