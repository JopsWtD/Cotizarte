package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import java.io.Serializable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDetailId implements Serializable {
    private Long recipeId;
    private Long ingredientId;
}
