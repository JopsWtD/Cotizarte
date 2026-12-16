package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.domain.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CategoryRepositoryPort {

    Category save(Category category);

    Optional<Category> findById(Long id);

    Optional<Category> findByIdAndBakeryId(Long id, Long bakeryId);

    Page<Category> findByBakeryId(Long bakeryId, Pageable pageable);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);

    void delete(Category category);
}
