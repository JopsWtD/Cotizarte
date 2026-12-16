package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface SizeRepositoryPort {

    Size save(Size size);

    Optional<Size> findById(Long id);

    Optional<Size> findByIdAndBakeryId(Long id, Long bakeryId);

    /** active == null devuelve todos los tamaños de la repostería. */
    Page<Size> findByBakeryId(Long bakeryId, Boolean active, Pageable pageable);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);
}
