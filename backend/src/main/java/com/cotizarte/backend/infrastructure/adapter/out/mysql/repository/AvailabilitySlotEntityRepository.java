package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.AvailabilitySlotEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface AvailabilitySlotEntityRepository extends JpaRepository<AvailabilitySlotEntity, Long>, JpaSpecificationExecutor<AvailabilitySlotEntity> {
    @Query("select count(s) from AvailabilitySlotEntity s where s.bakeryId = :bakeryId and s.startDatetime < :end and s.endDatetime > :start and (:excludedId is null or s.id <> :excludedId)")
    long countOverlaps(@Param("bakeryId") Long bakeryId, @Param("start") LocalDateTime start,
                       @Param("end") LocalDateTime end, @Param("excludedId") Long excludedId);
}
