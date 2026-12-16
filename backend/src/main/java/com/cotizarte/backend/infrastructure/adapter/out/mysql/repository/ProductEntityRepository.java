package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductEntityRepository extends JpaRepository<ProductEntity, Long>, JpaSpecificationExecutor<ProductEntity> {

    Optional<ProductEntity> findByIdAndBakeryId(Long id, Long bakeryId);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);

    boolean existsByCategoryId(Long categoryId);
}
