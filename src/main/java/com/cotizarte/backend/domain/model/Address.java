package com.cotizarte.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    private Long id;

    private Long customerId;

    private String rawAddress;

    private String alias;

    private String landmark;
}
