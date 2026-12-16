package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryEntityRepository extends JpaRepository<CategoryEntity, Long> {

    Optional<CategoryEntity> findByIdAndBakeryId(Long id, Long bakeryId);

    Page<CategoryEntity> findByBakeryId(Long bakeryId, Pageable pageable);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);
}
