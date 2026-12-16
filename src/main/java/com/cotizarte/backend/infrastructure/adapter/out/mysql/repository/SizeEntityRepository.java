package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.SizeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SizeEntityRepository extends JpaRepository<SizeEntity, Long> {

    Optional<SizeEntity> findByIdAndBakeryId(Long id, Long bakeryId);

    Page<SizeEntity> findByBakeryId(Long bakeryId, Pageable pageable);

    Page<SizeEntity> findByBakeryIdAndActive(Long bakeryId, boolean active, Pageable pageable);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);
}
