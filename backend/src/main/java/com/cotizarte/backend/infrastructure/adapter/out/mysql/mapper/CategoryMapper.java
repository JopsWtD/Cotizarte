package com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper;

import com.cotizarte.backend.domain.model.Category;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CategoryEntity;

public final class CategoryMapper {

    private CategoryMapper() {
    }

    public static CategoryEntity toEntity(Category category) {

        if (category == null) return null;

        return CategoryEntity.builder()
                .id(category.getId())
                .bakeryId(category.getBakeryId())
                .name(category.getName())
                .build();
    }

    public static Category toModel(CategoryEntity entity) {

        if (entity == null) return null;

        return Category.builder()
                .id(entity.getId())
                .bakeryId(entity.getBakeryId())
                .name(entity.getName())
                .build();
    }
}
