package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.dto.ProductSearchCriteria;
import com.cotizarte.backend.application.port.out.ProductRepositoryPort;
import com.cotizarte.backend.domain.model.Product;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.helper.ProductSpecification;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.ProductMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.ProductEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductAdapter implements ProductRepositoryPort {

    private final ProductEntityRepository productEntityRepository;

    @Override
    public Product save(Product product) {
        return ProductMapper.toModel(productEntityRepository.save(ProductMapper.toEntity(product)));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productEntityRepository.findById(id).map(ProductMapper::toModel);
    }

    @Override
    public Optional<Product> findByIdAndBakeryId(Long id, Long bakeryId) {
        return productEntityRepository.findByIdAndBakeryId(id, bakeryId).map(ProductMapper::toModel);
    }

    @Override
    public Page<Product> search(ProductSearchCriteria criteria, Pageable pageable) {
        ProductSearchCriteria safeCriteria = criteria != null ? criteria : new ProductSearchCriteria();
        return productEntityRepository.findAll(ProductSpecification.fromCriteria(safeCriteria), pageable)
                .map(ProductMapper::toModel);
    }

    @Override
    public boolean existsByBakeryIdAndName(Long bakeryId, String name) {
        return productEntityRepository.existsByBakeryIdAndName(bakeryId, name);
    }

    @Override
    public boolean existsByBakeryIdAndNameAndIdNot(Long bakeryId, String name, Long id) {
        return productEntityRepository.existsByBakeryIdAndNameAndIdNot(bakeryId, name, id);
    }

    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return productEntityRepository.existsByCategoryId(categoryId);
    }
}
