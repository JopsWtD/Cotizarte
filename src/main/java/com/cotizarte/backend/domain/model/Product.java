package com.cotizarte.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private Long id;

    private Long bakeryId;

    private Long categoryId;

    private String name;

    private String description;

    private String imageUrl;

    private boolean active;
}
