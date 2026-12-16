package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.BakeryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BakeryEntityRepository extends JpaRepository<BakeryEntity, Long>, JpaSpecificationExecutor<BakeryEntity> {

    /** SELECT ... FOR UPDATE sobre la fila de la repostería. Requiere una transacción activa. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BakeryEntity b where b.id = :id")
    Optional<BakeryEntity> findByIdForUpdate(@Param("id") Long id);
}
