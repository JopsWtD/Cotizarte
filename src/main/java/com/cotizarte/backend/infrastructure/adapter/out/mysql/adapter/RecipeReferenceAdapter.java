package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.RecipeReferencePort;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Consulta nativa de solo lectura sobre recipes. No define una entidad Recipe para no duplicar
 * el módulo de recetas de la rama feature/inventory-orders.
 */
@Repository
@RequiredArgsConstructor
public class RecipeReferenceAdapter implements RecipeReferencePort {

    private final EntityManager entityManager;

    @Override
    public boolean existsActiveRecipeInBakery(Long recipeId, Long bakeryId) {
        if (recipeId == null || bakeryId == null) {
            return false;
        }
        Number count = (Number) entityManager.createNativeQuery(
                        "SELECT COUNT(*) FROM recipes WHERE id = :recipeId AND bakery_id = :bakeryId AND is_active = 1")
                .setParameter("recipeId", recipeId)
                .setParameter("bakeryId", bakeryId)
                .getSingleResult();
        return count.longValue() > 0;
    }
}
