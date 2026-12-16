package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RecipeDetailEntityRepository extends JpaRepository<RecipeDetailEntity, RecipeDetailId> {
    List<RecipeDetailEntity> findAllByRecipeId(Long recipeId);
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RecipeDetailEntity d where d.recipeId = :recipeId")
    void deleteByRecipeId(@Param("recipeId") Long recipeId);
}
