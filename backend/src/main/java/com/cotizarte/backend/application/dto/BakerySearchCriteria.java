package com.cotizarte.backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BakerySearchCriteria {

    private String name;

    private Long adminId;

    private Boolean active;
}
