package com.cotizarte.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Size {

    private Long id;

    private Long bakeryId;

    private String name;

    private BigDecimal weight;

    private boolean active;
}
