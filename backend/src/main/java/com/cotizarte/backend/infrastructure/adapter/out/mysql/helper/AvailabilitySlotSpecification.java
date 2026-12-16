package com.cotizarte.backend.infrastructure.adapter.out.mysql.helper;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.AvailabilitySlotEntity;
import org.springframework.data.jpa.domain.Specification;
import java.util.Locale;
import com.cotizarte.backend.domain.enums.*;

public final class AvailabilitySlotSpecification {
    private AvailabilitySlotSpecification() {}
    public static Specification<AvailabilitySlotEntity> scopeIs(Long id) {
        return (root, query, cb) -> cb.equal(root.get("bakeryId"), id);
    }
    public static Specification<AvailabilitySlotEntity> statusIs(AvailabilitySlotStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}
