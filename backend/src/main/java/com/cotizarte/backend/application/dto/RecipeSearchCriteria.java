package com.cotizarte.backend.application.dto;

import lombok.*;
import com.cotizarte.backend.domain.enums.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class RecipeSearchCriteria {
    private String name;
    private Boolean active;
}
