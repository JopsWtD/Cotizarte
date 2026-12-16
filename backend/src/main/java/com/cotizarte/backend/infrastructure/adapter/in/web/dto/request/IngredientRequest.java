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
public class IngredientRequest {
    @NotBlank @Size(max = 100)
    private String name;

    @NotNull
    private MeasurementUnit measurementUnit;

    @Positive @Digits(integer = 4, fraction = 2)
    private BigDecimal gramsPerUnit;

    @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 4)
    private BigDecimal stock;

}
