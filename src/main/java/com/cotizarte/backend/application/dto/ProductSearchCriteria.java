package com.cotizarte.backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchCriteria {

    private Long bakeryId;

    private Long categoryId;

    private String name;

    private Boolean active;
}
