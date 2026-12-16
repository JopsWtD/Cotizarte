package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.application.dto.BakerySearchCriteria;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.BakeryEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public final class BakerySpecification {

    private BakerySpecification() {
    }

    public static Specification<BakeryEntity> fromCriteria(BakerySearchCriteria criteria) {
        return Specification.allOf(List.of(
                nameContains(criteria.getName()),
                adminIdIs(criteria.getAdminId()),
                hasActive(criteria.getActive())
        ));
    }

    public static Specification<BakeryEntity> nameContains(String name) {
        return (root, query, criteriaBuilder) ->
                (name == null || name.isBlank()) ? null
                        : criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + name.trim().toLowerCase() + "%");
    }

    public static Specification<BakeryEntity> adminIdIs(Long adminId) {
        return (root, query, criteriaBuilder) ->
                adminId == null ? null
                        : criteriaBuilder.equal(root.get("adminId"), adminId);
    }

    public static Specification<BakeryEntity> hasActive(Boolean active) {
        return (root, query, criteriaBuilder) ->
                active == null ? null
                        : criteriaBuilder.equal(root.get("active"), active);
    }
}
