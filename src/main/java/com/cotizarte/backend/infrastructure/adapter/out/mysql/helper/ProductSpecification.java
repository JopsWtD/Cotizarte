package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<ProductEntity> fromCriteria(ProductSearchCriteria criteria) {
        return Specification.allOf(List.of(
                bakeryIdIs(criteria.getBakeryId()),
                categoryIdIs(criteria.getCategoryId()),
                nameContains(criteria.getName()),
                hasActive(criteria.getActive())
        ));
    }

    public static Specification<ProductEntity> bakeryIdIs(Long bakeryId) {
        return (root, query, criteriaBuilder) ->
                bakeryId == null ? null
                        : criteriaBuilder.equal(root.get("bakeryId"), bakeryId);
    }

    public static Specification<ProductEntity> categoryIdIs(Long categoryId) {
        return (root, query, criteriaBuilder) ->
                categoryId == null ? null
                        : criteriaBuilder.equal(root.get("categoryId"), categoryId);
    }

    public static Specification<ProductEntity> nameContains(String name) {
        return (root, query, criteriaBuilder) ->
                (name == null || name.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + name.trim().toLowerCase() + "%");
    }

    public static Specification<ProductEntity> hasActive(Boolean active) {
        return (root, query, criteriaBuilder) ->
                active == null ? null
                        : criteriaBuilder.equal(root.get("active"), active);
    }
}
