package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.ProductVariantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantEntityRepository extends JpaRepository<ProductVariantEntity, Long> {

    Optional<ProductVariantEntity> findByIdAndProductId(Long id, Long productId);

    Page<ProductVariantEntity> findByProductId(Long productId, Pageable pageable);

    Page<ProductVariantEntity> findByProductIdAndActive(Long productId, boolean active, Pageable pageable);

    List<ProductVariantEntity> findByProductIdAndActiveTrueOrderByIdAsc(Long productId);

    boolean existsByProductIdAndName(Long productId, String name);

    boolean existsByProductIdAndNameAndIdNot(Long productId, String name, Long id);
}
