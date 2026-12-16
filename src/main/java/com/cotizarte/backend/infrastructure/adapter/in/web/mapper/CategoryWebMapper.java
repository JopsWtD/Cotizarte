package com.cotizarte.backend.infrastructure.adapter.in.web.mapper;

import com.cotizarte.backend.domain.model.Category;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.CategoryRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryWebMapper {

    public Category toDomain(CategoryRequest request) {
        return Category.builder().name(request.getName()).build();
    }

    public CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder().id(category.getId()).bakeryId(category.getBakeryId())
                .name(category.getName()).build();
    }
}
