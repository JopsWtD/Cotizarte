package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerEntityRepository extends JpaRepository<CustomerEntity, Long> {

    @Override
    @EntityGraph(attributePaths = "user")
    Optional<CustomerEntity> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "user")
    Page<CustomerEntity> findAll(Pageable pageable);

}
