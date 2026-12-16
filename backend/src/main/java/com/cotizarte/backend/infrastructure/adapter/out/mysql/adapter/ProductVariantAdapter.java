package com.cotizarte.backend.infrastructure.adapter.out.mysql.adapter;

import com.cotizarte.backend.application.port.out.ProductVariantRepositoryPort;
import com.cotizarte.backend.domain.model.ProductVariant;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.mapper.ProductVariantMapper;
import com.cotizarte.backend.infrastructure.adapter.out.mysql.repository.ProductVariantEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductVariantAdapter implements ProductVariantRepositoryPort {

    private final ProductVariantEntityRepository productVariantEntityRepository;

    @Override
    public ProductVariant save(ProductVariant productVariant) {
        return ProductVariantMapper.toModel(
                productVariantEntityRepository.save(ProductVariantMapper.toEntity(productVariant)));
    }

    @Override
    public Optional<ProductVariant> findById(Long id) {
        return productVariantEntityRepository.findById(id).map(ProductVariantMapper::toModel);
    }

    @Override
    public Optional<ProductVariant> findByIdAndProductId(Long id, Long productId) {
        return productVariantEntityRepository.findByIdAndProductId(id, productId).map(ProductVariantMapper::toModel);
    }

    @Override
    public Page<ProductVariant> findByProductId(Long productId, Boolean active, Pageable pageable) {
        return (active == null
                ? productVariantEntityRepository.findByProductId(productId, pageable)
                : productVariantEntityRepository.findByProductIdAndActive(productId, active, pageable))
                .map(ProductVariantMapper::toModel);
    }

    @Override
    public List<ProductVariant> findActiveByProductId(Long productId) {
        return productVariantEntityRepository.findByProductIdAndActiveTrueOrderByIdAsc(productId).stream()
                .map(ProductVariantMapper::toModel)
                .toList();
    }

    @Override
    public boolean existsByProductIdAndName(Long productId, String name) {
        return productVariantEntityRepository.existsByProductIdAndName(productId, name);
    }

    @Override
    public boolean existsByProductIdAndNameAndIdNot(Long productId, String name, Long id) {
        return productVariantEntityRepository.existsByProductIdAndNameAndIdNot(productId, name, id);
    }
}
