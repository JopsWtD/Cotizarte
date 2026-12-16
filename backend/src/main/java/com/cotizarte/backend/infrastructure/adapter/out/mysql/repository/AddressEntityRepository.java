package com.cotizarte.backend.infrastructure.adapter.out.mysql.repository;

import com.cotizarte.backend.infrastructure.adapter.out.mysql.entity.AddressEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressEntityRepository extends JpaRepository<AddressEntity, Long> {

    Optional<AddressEntity> findByIdAndCustomerId(Long id, Long customerId);

    Page<AddressEntity> findByCustomerId(Long customerId, Pageable pageable);
}
