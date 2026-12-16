package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.RecipeEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface RecipeEntityRepository extends JpaRepository<RecipeEntity, Long>, JpaSpecificationExecutor<RecipeEntity> {
}
