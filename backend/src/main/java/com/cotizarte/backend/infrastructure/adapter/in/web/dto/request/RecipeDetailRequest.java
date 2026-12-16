package com.cotizarte.backend.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.cotizarte.backend.domain.enums.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDetailRequest {
    @NotNull @Positive private Long ingredientId;
    @NotNull @Positive @Digits(integer = 6, fraction = 4) private BigDecimal quantity;
}
