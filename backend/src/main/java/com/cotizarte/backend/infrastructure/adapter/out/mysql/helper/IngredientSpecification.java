package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.IngredientEntity;
import org.springframework.data.jpa.domain.Specification;
import java.util.Locale;
import com.cotizarte.backend.domain.enums.*;

public final class IngredientSpecification {
    private IngredientSpecification() {}
    public static Specification<IngredientEntity> scopeIs(Long id) {
        return (root, query, cb) -> cb.equal(root.get("bakeryId"), id);
    }
    public static Specification<IngredientEntity> nameStartsWith(String name) {
        return (root, query, cb) -> name == null || name.isBlank() ? null
                : cb.like(cb.lower(root.get("name")), escape(name.strip().toLowerCase(Locale.ROOT)) + "%", '\\');
    }
    private static String escape(String s) { return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_"); }
    public static Specification<IngredientEntity> activeIs(Boolean active) {
        return (root, query, cb) -> active == null ? null : cb.equal(root.get("active"), active);
    }
}
