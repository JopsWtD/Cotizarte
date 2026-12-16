package com.cotizarte.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Bakery {

    private Long id;

    private Long adminId;

    private String name;

    private String logo;

    private String address;

    private String phone;

    private String description;

    private boolean active;
}
