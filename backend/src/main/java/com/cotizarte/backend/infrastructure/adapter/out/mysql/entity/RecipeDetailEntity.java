package com.cotizarte.backend.infrastructure.adapter.out.mysql.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "recipe_details")
@IdClass(RecipeDetailId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDetailEntity {
    @Id
    @Column(name = "recipe_id", nullable = false)
    private Long recipeId;

    @Id
    @Column(name = "ingredient_id", nullable = false)
    private Long ingredientId;

    @Column(name = "quantity", nullable = false, precision = 10, scale = 4)
    private BigDecimal quantity;
}
