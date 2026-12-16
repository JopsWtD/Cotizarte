package com.cotizarte.backend.application.port.out;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductRepositoryPort {

    Product save(Product product);

    Optional<Product> findById(Long id);

    Optional<Product> findByIdAndBakeryId(Long id, Long bakeryId);

    Page<Product> search(ProductSearchCriteria criteria, Pageable pageable);

    boolean existsByBakeryIdAndName(Long bakeryId, String name);

    boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id);

    boolean existsByCategoryId(Long categoryId);
}
