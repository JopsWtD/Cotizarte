package com.cotizarte.backend.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;
import lombok.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDetail {
    private Long recipeId;
    private Long ingredientId;
    private BigDecimal quantity;
}
