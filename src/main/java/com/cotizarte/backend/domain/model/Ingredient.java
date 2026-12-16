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
public class Ingredient {
    private Long id;
    private Long bakeryId;
    private String name;
    private MeasurementUnit measurementUnit;
    private BigDecimal gramsPerUnit;
    private BigDecimal stock;
    private boolean active;
}
