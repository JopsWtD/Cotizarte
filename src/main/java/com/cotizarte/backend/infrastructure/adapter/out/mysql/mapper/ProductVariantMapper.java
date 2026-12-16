package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.ProductVariant;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.ProductVariantEntity;

public final class ProductVariantMapper {

    private ProductVariantMapper() {
    }

    public static ProductVariantEntity toEntity(ProductVariant productVariant) {

        if (productVariant == null) return null;

        return ProductVariantEntity.builder()
                .id(productVariant.getId())
                .productId(productVariant.getProductId())
                .sizeId(productVariant.getSizeId())
                .recipeId(productVariant.getRecipeId())
                .name(productVariant.getName())
                .weight(productVariant.getWeight())
                .units(productVariant.getUnits())
                .price(productVariant.getPrice())
                .active(productVariant.isActive())
                .build();
    }

    public static ProductVariant toModel(ProductVariantEntity entity) {

        if (entity == null) return null;

        return ProductVariant.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .sizeId(entity.getSizeId())
                .recipeId(entity.getRecipeId())
                .name(entity.getName())
                .weight(entity.getWeight())
                .units(entity.getUnits())
                .price(entity.getPrice())
                .active(entity.isActive())
                .build();
    }
}
