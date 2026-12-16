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
public class RecipeRequest {
    @NotBlank @Size(max = 150)
    private String name;

    @NotNull @DecimalMin("0") @DecimalMax("20") @Digits(integer = 3, fraction = 2)
    private BigDecimal wastePercentage;

    @NotEmpty @Size(max = 100)
    private List<@Valid @NotNull RecipeDetailRequest> details;

}
