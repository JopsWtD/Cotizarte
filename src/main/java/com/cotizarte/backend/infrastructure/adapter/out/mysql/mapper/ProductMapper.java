package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Product;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.ProductEntity;

public final class ProductMapper {

    private ProductMapper() {
    }

    public static ProductEntity toEntity(Product product) {

        if (product == null) return null;

        return ProductEntity.builder()
                .id(product.getId())
                .bakeryId(product.getBakeryId())
                .categoryId(product.getCategoryId())
                .name(product.getName())
                .description(product.getDescription())
                .imageUrl(product.getImageUrl())
                .active(product.isActive())
                .build();
    }

    public static Product toModel(ProductEntity entity) {

        if (entity == null) return null;

        return Product.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .categoryId(entity.getCategoryId())
                .name(entity.getName())
                .description(entity.getDescription())
                .imageUrl(entity.getImageUrl())
                .active(entity.isActive())
                .build();
    }
}
